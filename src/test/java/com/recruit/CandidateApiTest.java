package com.recruit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.config.DevelopmentCandidateSeeder;
import com.recruit.repository.CandidateRepository;
import org.junit.jupiter.api.AfterEach;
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

    @LocalServerPort
    private int port;

    @Autowired
    private CandidateRepository repository;

    @Autowired
    private ApplicationContext context;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void createsReadsUpdatesAndDeletesCandidate() throws Exception {
        assertTrue(context.getBeansOfType(DevelopmentCandidateSeeder.class).isEmpty());
        var created = request("POST", "", """
                {"fullName":"Ada Example","email":"ADA@example.com","phone":"+12025550101",
                 "gender":"Female","currentSalary":120000.50,"minimumExpectedSalary":140000.00,
                 "currentCompany":"Example","profileSummary":"Java developer",
                 "id":999,"createdAt":"2000-01-01T00:00:00Z"}
                """);
        assertEquals(201, created.statusCode(), created.body());
        JsonNode candidate = json.readTree(created.body());
        long id = candidate.path("id").asLong();
        assertNotEquals(999, id);
        assertEquals("ada@example.com", candidate.path("email").asText());
        assertEquals(30, candidate.path("noticePeriodDays").asInt());
        assertFalse(candidate.path("emailVerified").asBoolean());
        assertTrue(candidate.path("willingToWork").asBoolean());
        assertNotEquals("2000-01-01T00:00:00Z", candidate.path("createdAt").asText());
        assertEquals("120000.5", candidate.path("currentSalary").asText());
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith("/api/candidates/" + id));
        assertEquals(1, repository.count());
        assertEquals(200, request("GET", "/" + id, null).statusCode());
        assertEquals(1, json.readTree(request("GET", "", null).body()).size());

        var updated = request("PUT", "/" + id, """
                {"fullName":"Ada Updated","email":"ada@example.com","phone":"+12025550101",
                 "willingToRelocate":true,"totalExperienceYears":5}
                """);
        assertEquals(200, updated.statusCode(), updated.body());
        JsonNode changed = json.readTree(updated.body());
        assertEquals(id, changed.path("id").asLong());
        assertEquals(candidate.path("createdAt"), changed.path("createdAt"));
        assertEquals("Ada Updated", repository.findById(id).orElseThrow().getFullName());
        assertTrue(changed.path("willingToRelocate").asBoolean());

        assertEquals(204, request("DELETE", "/" + id, null).statusCode());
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
                 "emailVerified":null,"minimumExpectedSalary":1.234}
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
                {"fullName":"Changed","email":"SECOND@example.com","phone":"+12025550101"}
                """).statusCode());
        assertEquals("first@example.com", repository.findById(id).orElseThrow().getEmail());
        assertEquals(2, repository.count());
    }

    @Test
    void returnsNotFoundForMissingCandidateAndBadRequestForInvalidId() throws Exception {
        assertEquals(404, request("GET", "/999999", null).statusCode());
        assertEquals(404, request("PUT", "/999999", """
                {"fullName":"Missing","email":"missing@example.com","phone":"+12025550101"}
                """).statusCode());
        assertEquals(404, request("DELETE", "/999999", null).statusCode());
        assertEquals(400, request("GET", "/invalid", null).statusCode());
        assertEquals(0, repository.count());
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/candidates" + path))
                .header("Content-Type", "application/json");
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
