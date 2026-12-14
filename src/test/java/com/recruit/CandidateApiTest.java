package com.recruit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.config.DevelopmentCandidateSeeder;
import com.recruit.repository.CandidateRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"dev", "test"})
@TestPropertySource(locations = "classpath:candidate-test.properties")
class CandidateApiTest {
    private final ObjectMapper json = new ObjectMapper();
    private final Set<Long> createdIds = new HashSet<>();

    @LocalServerPort
    private int port;

    @Autowired
    private CandidateRepository repository;

    @Autowired
    private ApplicationContext context;

    @BeforeEach
    void requiresEmptyTestDatabase() {
        assertEquals(0, repository.count(), "API tests require an empty test database; existing records are not deleted");
    }

    @AfterEach
    void cleanUp() {
        repository.deleteAllById(createdIds);
    }

    @Test
    void createsReadsUpdatesAndDeletesCandidate() throws Exception {
        assertTrue(context.getBeansOfType(DevelopmentCandidateSeeder.class).isEmpty());
        var created = request("POST", "", """
                {"fullName":"Ada Example","email":"ADA@example.com","phone":"+12025550101",
                 "gender":"Female","currentSalary":120000.50,"minimumExpectedSalary":140000.00,
                 "currentCompany":"Example","profileSummary":"Java developer"}
                """);
        assertEquals(201, created.statusCode(), created.body());
        JsonNode candidate = json.readTree(created.body());
        long id = candidate.path("id").asLong();
        assertTrue(candidate.hasNonNull("version"));
        assertEquals("ada@example.com", candidate.path("email").asText());
        assertEquals(30, candidate.path("noticePeriodDays").asInt());
        assertFalse(candidate.path("emailVerified").asBoolean());
        assertTrue(candidate.path("willingToWork").asBoolean());
        assertTrue(candidate.hasNonNull("createdAt"));
        assertEquals("120000.5", candidate.path("currentSalary").asText());
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith("/api/v1/candidates/" + id));
        assertEquals(1, repository.count());
        assertEquals(200, request("GET", "/" + id, null).statusCode());
        assertEquals(1, json.readTree(request("GET", "", null).body()).path("items").size());

        var updated = request("PUT", "/" + id, """
                {"fullName":"Ada Updated","email":"ada@example.com","phone":"+12025550101",
                 "willingToRelocate":true,"totalExperienceYears":5,"version":%d}
                """.formatted(candidate.path("version").asLong()));
        assertEquals(200, updated.statusCode(), updated.body());
        JsonNode changed = json.readTree(updated.body());
        assertEquals(id, changed.path("id").asLong());
        assertEquals(candidate.path("createdAt"), changed.path("createdAt"));
        assertEquals("Ada Updated", repository.findById(id).orElseThrow().getFullName());
        assertTrue(changed.path("willingToRelocate").asBoolean());
        assertTrue(changed.path("version").asLong() > candidate.path("version").asLong());
        assertTrue(changed.path("currentCompany").isNull());

        assertEquals(204, request("DELETE", "/" + id + "?version=" + changed.path("version").asLong(), null).statusCode());
        assertEquals(404, request("GET", "/" + id, null).statusCode());
        assertTrue(repository.findById(id).isEmpty());
    }

    @Test
    void rejectsInvalidInputWithoutPersistingIt() throws Exception {
        var response = request("POST", "", """
                {"fullName":"","email":"invalid","phone":"bad","gender":"unknown",
                 "currentSalary":-1,"noticePeriodDays":-1,"willingToTravelPercentage":101,
                 "totalExperienceYears":-1,"profilePictureUrl":"not-a-url"}
                """);
        assertEquals(400, response.statusCode(), response.body());
        JsonNode errors = json.readTree(response.body()).path("errors");
        for (String field : new String[] {"fullName", "email", "phone", "gender", "currentSalary",
                "noticePeriodDays", "willingToTravelPercentage", "totalExperienceYears", "profilePictureUrl"}) {
            assertTrue(errors.has(field), field + ": " + response.body());
        }
        assertEquals(400, request("POST", "", """
                {"fullName":"Ada","email":"ada@example.com","phone":"+12025550101",
                 "noticePeriodDays":null,"minimumExpectedSalary":1.234}
                """).statusCode());
        assertEquals(400, request("POST", "", "{broken").statusCode());
        assertEquals(0, repository.count());
    }

    @Test
    void rejectsDuplicateEmailsOnCreateAndUpdateWithoutChangingStoredData() throws Exception {
        var first = request("POST", "", """
                {"fullName":"First","email":"first@example.com","phone":"+12025550101"}
                """);
        assertEquals(201, first.statusCode(), first.body());
        long id = json.readTree(first.body()).path("id").asLong();
        var duplicate = request("POST", "", """
                {"fullName":"Duplicate","email":"FIRST@example.com","phone":"+12025550102"}
                """);
        assertEquals(409, duplicate.statusCode(), duplicate.body());
        assertEquals(201, request("POST", "", """
                {"fullName":"Second","email":"second@example.com","phone":"+12025550102"}
                """).statusCode());
        assertEquals(409, request("PUT", "/" + id, """
                {"fullName":"Changed","email":"SECOND@example.com","phone":"+12025550101","version":0}
                """).statusCode());
        assertEquals(409, request("PATCH", "/" + id, """
                {"email":"SECOND@example.com","version":0}
                """).statusCode());
        assertEquals("first@example.com", repository.findById(id).orElseThrow().getEmail());
        assertEquals(2, repository.count());
    }

    @Test
    void returnsNotFoundForMissingCandidateAndBadRequestForInvalidId() throws Exception {
        assertEquals(404, request("GET", "/999999", null).statusCode());
        assertEquals(404, request("PUT", "/999999", """
                {"fullName":"Missing","email":"missing@example.com","phone":"+12025550101","version":0}
                """).statusCode());
        assertEquals(404, request("PATCH", "/999999", """
                {"fullName":"Missing","version":0}
                """).statusCode());
        assertEquals(404, request("DELETE", "/999999?version=0", null).statusCode());
        assertEquals(400, request("GET", "/invalid", null).statusCode());
        assertEquals(0, repository.count());
    }

    @Test
    void paginatesWithStableOrderingAndRejectsOutOfRangeParameters() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertEquals(201, request("POST", "", """
                    {"fullName":"Page Example","email":"page%d@example.com","phone":"+12025550101"}
                    """.formatted(i)).statusCode());
        }
        JsonNode first = json.readTree(request("GET", "?page=0&size=2", null).body());
        JsonNode second = json.readTree(request("GET", "?page=1&size=2", null).body());
        assertEquals(2, first.path("items").size());
        assertEquals(0, first.path("page").asInt());
        assertEquals(2, first.path("size").asInt());
        assertEquals(3, first.path("totalElements").asLong());
        assertEquals(2, first.path("totalPages").asInt());
        assertEquals(1, second.path("items").size());
        assertTrue(first.path("items").get(1).path("id").asLong()
                < second.path("items").get(0).path("id").asLong());
        assertEquals(0, json.readTree(request("GET", "?page=5&size=2", null).body()).path("items").size());
        assertEquals(20, json.readTree(request("GET", "", null).body()).path("size").asInt());
        assertEquals(200, request("GET", "?size=100", null).statusCode());
        for (String query : new String[] {"?page=-1", "?size=0", "?size=101", "?size=no",
                "?page=2147483647&size=100"}) {
            assertEquals(400, request("GET", query, null).statusCode(), query);
        }
    }

    @Test
    void searchesCandidatesWithCombinedFiltersAndStablePagination() throws Exception {
        JsonNode jane = createSearchCandidate("""
                {"fullName":"Jane Developer","email":"jane@example.com","phone":"+12025550101",
                 "currentLocation":"London","preferredRole":"Backend Developer","totalExperienceYears":3,
                 "noticePeriodDays":30,"skills":[{"skillName":"Java"},{"skillName":"java"}]}
                """);
        createSearchCandidate("""
                {"fullName":"Jane Script","email":"script@example.com","phone":"+12025550101",
                 "currentLocation":"London","preferredRole":"Backend Developer","totalExperienceYears":5,
                 "noticePeriodDays":45,"skills":[{"skillName":"JavaScript"}]}
                """);
        JsonNode john = createSearchCandidate("""
                {"fullName":"John Smith","email":"john@example.com","phone":"+12025550101",
                 "currentLocation":"York","preferredRole":"Backend Developer","totalExperienceYears":7,
                 "noticePeriodDays":10,"skills":[{"skillName":"JAVA"}]}
                """);
        createSearchCandidate("""
                {"fullName":"Unspecified","email":"none@example.com","phone":"+12025550101"}
                """);

        JsonNode combined = search("/search?q=JANE&skill=JAVA&location=lond&minExperience=3"
                + "&maxExperience=3&preferredRole=BACKEND&maxNoticePeriod=30");
        assertEquals(1, combined.path("totalElements").asInt());
        assertEquals(jane.path("id"), combined.path("items").get(0).path("id"));
        assertEquals(1, search("/search?q=SCRIPT%40EXAMPLE").path("totalElements").asInt());
        assertEquals(2, search("/search?q=jAnE").path("totalElements").asInt());
        assertEquals(1, search("/search?location=yOrK").path("totalElements").asInt());
        assertEquals(3, search("/search?preferredRole=DEVELOPER").path("totalElements").asInt());
        assertEquals(2, search("/search?minExperience=3&maxExperience=5").path("totalElements").asInt());
        assertEquals(3, search("/search?maxNoticePeriod=30").path("totalElements").asInt());

        JsonNode first = search("/search?skill=java&page=0&size=1");
        JsonNode second = search("/search?skill=java&page=1&size=1");
        assertEquals(2, first.path("totalElements").asInt());
        assertEquals(2, first.path("totalPages").asInt());
        assertEquals(jane.path("id"), first.path("items").get(0).path("id"));
        assertEquals(john.path("id"), second.path("items").get(0).path("id"));
        assertEquals(json.readTree(request("GET", "", null).body()), search("/search"));
    }

    @Test
    void searchEscapesWildcardsAndRejectsInvalidFilters() throws Exception {
        createSearchCandidate("""
                {"fullName":"Percent 100%_!","email":"literal@example.com","phone":"+12025550101"}
                """);
        createSearchCandidate("""
                {"fullName":"Other Candidate","email":"other@example.com","phone":"+12025550101"}
                """);
        assertEquals(1, search("/search?q=%25_%21").path("totalElements").asInt());
        assertEquals(0, search("/search?location=%25").path("totalElements").asInt());
        for (String query : new String[] {
                "?q=%20", "?skill=%20", "?location=%20", "?preferredRole=%20",
                "?minExperience=-1", "?maxExperience=-1", "?maxNoticePeriod=-1",
                "?minExperience=5&maxExperience=3", "?minExperience=1.5",
                "?page=-1", "?size=0", "?size=101", "?page=2147483647&size=100"}) {
            assertEquals(400, request("GET", "/search" + query, null).statusCode(), query);
        }
    }

    @Test
    void searchesForAllRepeatedSkillsWithoutDuplicateCandidates() throws Exception {
        JsonNode first = createSearchCandidate("""
                {"fullName":"Both One","email":"both1@example.com","phone":"+12025550101",
                 "currentLocation":"London","skills":[{"skillName":"Java"},{"skillName":"JAVA"},
                 {"skillName":"Spring"},{"skillName":"C,C++"}]}
                """);
        createSearchCandidate("""
                {"fullName":"Java Only","email":"java@example.com","phone":"+12025550101",
                 "currentLocation":"London","skills":[{"skillName":"Java"}]}
                """);
        JsonNode second = createSearchCandidate("""
                {"fullName":"Both Two","email":"both2@example.com","phone":"+12025550101",
                 "currentLocation":"York","skills":[{"skillName":"Spring"},{"skillName":"java"}]}
                """);
        createSearchCandidate("""
                {"fullName":"Spring Only","email":"spring@example.com","phone":"+12025550101",
                 "currentLocation":"London","skills":[{"skillName":"Spring"}]}
                """);

        JsonNode page1 = search("/search?skill=JAVA&skill=spring&page=0&size=1");
        JsonNode page2 = search("/search?skill=JAVA&skill=spring&page=1&size=1");
        assertEquals(2, page1.path("totalElements").asInt());
        assertEquals(2, page1.path("totalPages").asInt());
        assertEquals(first.path("id"), page1.path("items").get(0).path("id"));
        assertEquals(second.path("id"), page2.path("items").get(0).path("id"));
        assertEquals(1, search("/search?skill=Java&skill=Spring&location=London").path("totalElements").asInt());
        assertEquals(2, search("/search?skill=Java&skill=java&skill=Spring").path("totalElements").asInt());
        assertEquals(0, search("/search?skill=Java&skill=Missing").path("totalElements").asInt());
        assertEquals(1, search("/search?skill=C%2CC%2B%2B").path("totalElements").asInt());
        assertEquals(400, request("GET", "/search?skill=Java&skill=%20", null).statusCode());
    }

    private JsonNode createSearchCandidate(String body) throws Exception {
        var response = request("POST", "/profile", body);
        assertEquals(201, response.statusCode(), response.body());
        return json.readTree(response.body());
    }

    private JsonNode search(String path) throws Exception {
        var response = request("GET", path, null);
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body());
    }

    @Test
    void rejectsServerManagedAndUnknownFieldsRatherThanBindingEntities() throws Exception {
        for (String field : new String[] {"id", "createdAt", "updatedAt", "emailVerified", "phoneVerified",
                "emailVerifiedAt", "phoneVerifiedAt", "lastActiveAt", "unknownField"}) {
            var response = request("POST", "", """
                    {"fullName":"Protected Example","email":"protected@example.com","phone":"+12025550101","%s":null}
                    """.formatted(field));
            assertEquals(400, response.statusCode(), field + ": " + response.body());
        }
        assertEquals(400, request("POST", "", """
                {"fullName":"Protected Example","email":"protected@example.com","phone":"+12025550101","version":0}
                """).statusCode());
        assertEquals(0, repository.count());
    }

    @Test
    void patchesOnlySuppliedFieldsAndAllowsClearingOptionalValues() throws Exception {
        JsonNode created = createExample();
        long id = created.path("id").asLong();
        var response = request("PATCH", "/" + id, """
                {"version":%d,"fullName":"Patched Name","currentCompany":null}
                """.formatted(created.path("version").asLong()), "application/merge-patch+json");
        assertEquals(200, response.statusCode(), response.body());
        JsonNode patched = json.readTree(response.body());
        assertEquals("Patched Name", patched.path("fullName").asText());
        assertTrue(patched.path("currentCompany").isNull());
        assertEquals(created.path("email"), patched.path("email"));
        assertEquals(created.path("noticePeriodDays"), patched.path("noticePeriodDays"));
        assertEquals(created.path("createdAt"), patched.path("createdAt"));
        assertTrue(patched.path("version").asLong() > created.path("version").asLong());
        long version = patched.path("version").asLong();
        for (String field : new String[] {"fullName", "email", "phone", "willingToWork", "noticePeriodDays"}) {
            assertEquals(400, request("PATCH", "/" + id, """
                    {"version":%d,"%s":null}
                    """.formatted(version, field)).statusCode(), field);
        }
        for (String field : new String[] {"id", "emailVerified", "phoneVerifiedAt", "createdAt", "unknownField"}) {
            assertEquals(400, request("PATCH", "/" + id, """
                    {"version":%d,"%s":null}
                    """.formatted(version, field)).statusCode(), field);
        }
        assertEquals(400, request("PATCH", "/" + id, """
                {"version":%d,"currentSalary":-1}
                """.formatted(version)).statusCode());
        assertEquals(400, request("PATCH", "/" + id, """
                {"version":%d,"noticePeriodDays":"not-a-number"}
                """.formatted(version)).statusCode());
        assertEquals(400, request("PATCH", "/" + id, "[]").statusCode());
        assertEquals(400, request("PATCH", "/" + id, "null").statusCode());
        assertEquals(400, request("PATCH", "/" + id, """
                {"version":0.5,"fullName":"Invalid version"}
                """).statusCode());
        JsonNode persisted = json.readTree(request("GET", "/" + id, null).body());
        assertEquals(patched, persisted);
    }

    @Test
    void rejectsStaleAndMissingVersionsOnEveryMutation() throws Exception {
        JsonNode original = createExample();
        long id = original.path("id").asLong();
        long version = original.path("version").asLong();
        var updated = request("PATCH", "/" + id, """
                {"version":%d,"fullName":"Newer edit"}
                """.formatted(version));
        assertEquals(200, updated.statusCode(), updated.body());
        for (String method : new String[] {"PUT", "PATCH"}) {
            var stale = request(method, "/" + id, """
                    {"fullName":"Stale edit","email":"dto@example.com","phone":"+12025550101","version":%d}
                    """.formatted(version));
            assertEquals(409, stale.statusCode(), stale.body());
            assertEquals(400, request(method, "/" + id, """
                    {"fullName":"Missing version","email":"dto@example.com","phone":"+12025550101"}
                    """).statusCode());
        }
        assertEquals(409, request("DELETE", "/" + id + "?version=" + version, null).statusCode());
        assertEquals(400, request("DELETE", "/" + id, null).statusCode());
        assertEquals(400, request("DELETE", "/" + id + "?version=-1", null).statusCode());
        assertEquals(400, request("PUT", "/" + id, """
                {"fullName":"Invalid version","email":"dto@example.com","phone":"+12025550101","version":0.5}
                """).statusCode());
        assertEquals("Newer edit", json.readTree(request("GET", "/" + id, null).body()).path("fullName").asText());
        long current = json.readTree(updated.body()).path("version").asLong();
        assertEquals(204, request("DELETE", "/" + id + "?version=" + current, null).statusCode());
    }

    @Test
    void preservesServerManagedFieldsButResetsVerificationWhenContactChanges() throws Exception {
        JsonNode created = createExample();
        long id = created.path("id").asLong();
        var stored = repository.findById(id).orElseThrow();
        Instant verifiedAt = Instant.parse("2026-01-01T10:00:00Z");
        stored.setEmailVerified(true);
        stored.setPhoneVerified(true);
        stored.setEmailVerifiedAt(verifiedAt);
        stored.setPhoneVerifiedAt(verifiedAt);
        stored.setLastActiveAt(verifiedAt);
        repository.saveAndFlush(stored);

        JsonNode before = json.readTree(request("GET", "/" + id, null).body());
        var response = request("PUT", "/" + id, """
                {"fullName":"Renamed","email":"DTO@example.com","phone":"+12025550101","version":%d}
                """.formatted(before.path("version").asLong()));
        assertEquals(200, response.statusCode(), response.body());
        JsonNode updated = json.readTree(response.body());
        for (String field : new String[] {"emailVerified", "phoneVerified", "emailVerifiedAt",
                "phoneVerifiedAt", "lastActiveAt", "createdAt"}) {
            assertEquals(before.path(field), updated.path(field), field);
        }
        assertEquals(400, request("PUT", "/" + id, """
                {"fullName":"Tampered","email":"dto@example.com","phone":"+12025550101",
                 "version":%d,"emailVerified":false}
                """.formatted(updated.path("version").asLong())).statusCode());
        var changed = request("PATCH", "/" + id, """
                {"version":%d,"email":"new@example.com","phone":"+12025550102"}
                """.formatted(updated.path("version").asLong()));
        assertEquals(200, changed.statusCode(), changed.body());
        JsonNode contact = json.readTree(changed.body());
        assertFalse(contact.path("emailVerified").asBoolean());
        assertFalse(contact.path("phoneVerified").asBoolean());
        assertTrue(contact.path("emailVerifiedAt").isNull());
        assertTrue(contact.path("phoneVerifiedAt").isNull());
        assertEquals(before.path("lastActiveAt"), contact.path("lastActiveAt"));
    }

    private JsonNode createExample() throws Exception {
        var response = request("POST", "", """
                {"fullName":"DTO Example","email":"dto@example.com","phone":"+12025550101","currentCompany":"Example"}
                """);
        assertEquals(201, response.statusCode(), response.body());
        return json.readTree(response.body());
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        return request(method, path, body, "application/json");
    }

    private HttpResponse<String> request(String method, String path, String body, String contentType) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/candidates" + path))
                .header("Content-Type", contentType);
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        try (HttpClient client = HttpClient.newHttpClient()) {
            var response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (method.equals("POST") && response.statusCode() == 201) {
                createdIds.add(json.readTree(response.body()).path("id").asLong());
            }
            return response;
        }
    }
}
