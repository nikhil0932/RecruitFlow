package com.recruit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.ArrayList;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.model.Candidate;
import com.recruit.repository.CandidateRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:candidate-test.properties")
class CandidateProfileApiTest {
    private final ObjectMapper json = new ObjectMapper();

    @LocalServerPort
    private int port;
    @Autowired
    private CandidateRepository candidates;
    @Autowired
    private JdbcTemplate jdbc;

    private long candidateId;
    private long otherCandidateId;
    private final java.util.List<Long> createdProfileIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        candidateId = createCandidate();
        otherCandidateId = createCandidate();
    }

    @AfterEach
    void cleanUp() {
        candidates.deleteAllById(java.util.List.of(candidateId, otherCandidateId));
        candidates.deleteAllById(createdProfileIds);
        createdProfileIds.clear();
    }

    static Stream<Arguments> resources() {
        return Stream.of(
                Arguments.of("preferences", "{\"preferredRoles\":\"Developer\"}", "preferredRoles", "Architect"),
                Arguments.of("locations", "{\"locationName\":\"London\"}", "locationName", "Paris"),
                Arguments.of("experience", "{\"companyName\":\"Example\",\"designation\":\"Developer\",\"startDate\":\"2020-01-01\"}", "companyName", "New Company"),
                Arguments.of("education", "{\"institutionName\":\"Example University\",\"degree\":\"BSc\"}", "degree", "MSc"),
                Arguments.of("recognitions", "{\"title\":\"Certificate\"}", "title", "Award"),
                Arguments.of("online-profiles", "{\"platformName\":\"GitHub\",\"profileUrl\":\"https://example.com/user\"}", "profileUsername", "user"),
                Arguments.of("attachments", "{\"fileName\":\"resume.pdf\",\"fileUrl\":\"https://example.com/resume.pdf\"}", "fileName", "cv.pdf"),
                Arguments.of("recommendations", "{\"recommendationText\":\"Great colleague\"}", "recommendationText", "Excellent colleague")
        );
    }

    @ParameterizedTest
    @MethodSource("resources")
    void supportsCandidateScopedCrud(String resource, String body, String changedField, String value) throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/" + resource;
        var created = request("POST", path, body);
        assertEquals(201, created.statusCode(), created.body());
        JsonNode record = json.readTree(created.body());
        long id = record.path("id").asLong();
        assertEquals(candidateId, record.path("candidateId").asLong());
        assertFalse(record.has("version"));
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith(path + "/" + id));
        assertTrue(json.readTree(request("GET", path, null).body()).isArray());
        assertEquals(200, request("GET", path + "/" + id, null).statusCode());
        var patched = request("PATCH", path + "/" + id, "{\"" + changedField + "\":\"" + value + "\"}");
        assertEquals(200, patched.statusCode(), patched.body());
        assertEquals(value, json.readTree(patched.body()).path(changedField).asText());
        assertEquals(400, request("PATCH", path + "/" + id, "{\"candidateId\":1}").statusCode());

        String otherPath = "/api/v1/candidates/" + otherCandidateId + "/" + resource + "/" + id;
        assertEquals(404, request("GET", otherPath, null).statusCode());
        assertEquals(404, request("PATCH", otherPath, "{}").statusCode());
        assertEquals(404, request("DELETE", otherPath, null).statusCode());
        assertEquals(404, request("POST", "/api/v1/candidates/999999999/" + resource, body).statusCode());
        assertEquals(204, request("DELETE", path + "/" + id, null).statusCode());
        assertEquals(404, request("GET", path + "/" + id, null).statusCode());
    }

    @ParameterizedTest
    @MethodSource("invalidBodies")
    void rejectsInvalidInput(String resource, String body) throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/" + resource;
        assertEquals(400, request("POST", path, body).statusCode(), body);
    }

    @ParameterizedTest
    @MethodSource("resources")
    void deletingCandidateCascadesProfileRecords(String resource, String body, String changedField, String value) throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/" + resource;
        var created = request("POST", path, body);
        assertEquals(201, created.statusCode(), created.body());
        long id = json.readTree(created.body()).path("id").asLong();
        long version = candidates.findById(candidateId).orElseThrow().getVersion();
        assertEquals(204, request("DELETE", "/api/v1/candidates/" + candidateId + "?version=" + version, null).statusCode());
        String table = switch (resource) {
            case "preferences" -> "candidate_preferences";
            case "locations" -> "candidate_locations";
            case "experience" -> "candidate_experience";
            case "education" -> "candidate_education";
            case "recognitions" -> "candidate_recognitions";
            case "online-profiles" -> "candidate_online_profiles";
            case "attachments" -> "candidate_attachments";
            case "recommendations" -> "candidate_recommendations";
            default -> throw new IllegalArgumentException("Unexpected resource: " + resource);
        };
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE id = ?", Integer.class, id));
    }

    static Stream<Arguments> invalidBodies() {
        return Stream.of(
                Arguments.of("preferences", "{\"noticePeriodDays\":-1}"),
                Arguments.of("preferences", "{\"noticePeriodDays\":1.5}"),
                Arguments.of("locations", "{\"locationName\":\" \"}"),
                Arguments.of("experience", "{\"companyName\":\"Company\",\"designation\":\"Developer\"}"),
                Arguments.of("education", "{\"institutionName\":\"University\"}"),
                Arguments.of("recognitions", "{\"title\":\"Award\",\"isVerified\":true}"),
                Arguments.of("online-profiles", "{\"platformName\":\"GitHub\",\"profileUrl\":\"\"}"),
                Arguments.of("online-profiles", "{\"platformName\":\"GitHub\",\"profileUrl\":\"https://example.com\",\"isVerified\":true}"),
                Arguments.of("attachments", "{\"fileName\":\"\",\"fileUrl\":\"https://example.com/resume.pdf\"}"),
                Arguments.of("attachments", "{\"fileName\":\"resume.pdf\",\"fileUrl\":\"invalid\"}"),
                Arguments.of("attachments", "{\"fileName\":\"resume.pdf\",\"fileUrl\":\"https://example.com/resume.pdf\",\"attachmentType\":\"Unknown\"}"),
                Arguments.of("attachments", "{\"fileName\":\"resume.pdf\",\"fileUrl\":\"https://example.com/resume.pdf\",\"fileSizeKb\":-1}"),
                Arguments.of("attachments", "{\"fileName\":\"resume.pdf\",\"fileUrl\":\"https://example.com/resume.pdf\",\"fileSizeKb\":1.5}"),
                Arguments.of("recommendations", "{\"recommendationText\":\"Great\",\"isVerified\":true}"),
                Arguments.of("recommendations", "{\"recommendationText\":\"Great\",\"rating\":6}")
        );
    }

    @org.junit.jupiter.api.Test
    void preferencesAllowMultipleRecords() throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/preferences";
        assertEquals(201, request("POST", path, "{\"preferredRoles\":\"Developer\"}").statusCode());
        assertEquals(201, request("POST", path, "{\"preferredRoles\":\"Designer\"}").statusCode());
        assertEquals(2, json.readTree(request("GET", path, null).body()).size());
    }

    @org.junit.jupiter.api.Test
    void rejectsDuplicateOnlineProfilePlatform() throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/online-profiles";
        String body = "{\"platformName\":\"GitHub\",\"profileUrl\":\"https://example.com/user\"}";
        assertEquals(201, request("POST", path, body).statusCode());
        assertEquals(409, request("POST", path, body).statusCode());
    }

    @org.junit.jupiter.api.Test
    void patchPreservesBooleanAndDateValues() throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/experience";
        var created = request("POST", path, "{\"companyName\":\"Example\",\"designation\":\"Developer\","
                + "\"startDate\":\"2020-01-02\",\"isCurrentJob\":true}");
        assertEquals(201, created.statusCode(), created.body());
        JsonNode record = json.readTree(created.body());
        long id = record.path("id").asLong();
        assertTrue(record.path("isCurrentJob").asBoolean());
        var patched = request("PATCH", path + "/" + id, "{\"designation\":\"Architect\"}");
        assertEquals(200, patched.statusCode(), patched.body());
        JsonNode result = json.readTree(patched.body());
        assertTrue(result.path("isCurrentJob").asBoolean());
        assertEquals("2020-01-02", result.path("startDate").asText());
    }

    @org.junit.jupiter.api.Test
    void attachmentDefaultsAndPartialUpdatesPreserveMetadata() throws Exception {
        String path = "/api/v1/candidates/" + candidateId + "/attachments";
        var created = request("POST", path, "{\"fileName\":\" resume.pdf \","
                + "\"fileUrl\":\"https://example.com/resume.pdf\",\"fileSizeKb\":12,\"mimeType\":\"application/pdf\"}");
        assertEquals(201, created.statusCode(), created.body());
        JsonNode record = json.readTree(created.body());
        assertEquals("Resume", record.path("attachmentType").asText());
        assertEquals("resume.pdf", record.path("fileName").asText());
        assertEquals(12, record.path("fileSizeKb").asInt());
        assertNotNull(record.get("createdAt").textValue());
        assertNotNull(record.get("updatedAt").textValue());
        String url = path + "/" + record.path("id").asLong();
        var patched = request("PATCH", url, "{\"mimeType\":null,\"attachmentType\":\"Certificate\"}");
        assertEquals(200, patched.statusCode(), patched.body());
        JsonNode result = json.readTree(patched.body());
        assertEquals("Certificate", result.path("attachmentType").asText());
        assertEquals("https://example.com/resume.pdf", result.path("fileUrl").asText());
        assertTrue(result.path("mimeType").isNull());
        assertEquals(record.path("createdAt"), result.path("createdAt"));
        assertEquals(400, request("PATCH", url, "{\"fileUrl\":null}").statusCode());
        assertEquals(400, request("PATCH", url, "{\"fileSizeKb\":1.5}").statusCode());
    }

    @org.junit.jupiter.api.Test
    void profileCombinesAllCandidateDataWithoutOtherCandidates() throws Exception {
        String base = "/api/v1/candidates/" + candidateId;
        var empty = request("GET", base + "/profile", null);
        assertEquals(200, empty.statusCode(), empty.body());
        JsonNode emptyProfile = json.readTree(empty.body());
        JsonNode candidate = json.readTree(request("GET", base, null).body());
        candidate.fields().forEachRemaining(field -> assertEquals(field.getValue(), emptyProfile.get(field.getKey()), field.getKey()));
        String[][] related = {
                {"preferences", "preferences", "{\"preferredRoles\":\"Developer\"}"},
                {"locations", "locations", "{\"locationName\":\"London\"}"},
                {"experience", "experience", "{\"companyName\":\"Example\",\"designation\":\"Developer\",\"startDate\":\"2020-01-01\"}"},
                {"education", "education", "{\"institutionName\":\"University\",\"degree\":\"BSc\"}"},
                {"skills", "skills", "{\"skillName\":\"Java\"}"},
                {"languages", "languages", "{\"languageName\":\"English\"}"},
                {"recognitions", "recognitions", "{\"title\":\"Certificate\"}"},
                {"online-profiles", "onlineProfiles", "{\"platformName\":\"GitHub\",\"profileUrl\":\"https://example.com\"}"},
                {"attachments", "attachments", "{\"fileName\":\"resume.pdf\",\"fileUrl\":\"https://example.com/resume.pdf\"}"},
                {"recommendations", "recommendations", "{\"recommendationText\":\"Great colleague\"}"}
        };
        for (String[] resource : related) {
            assertTrue(emptyProfile.path(resource[1]).isArray(), resource[1]);
            assertEquals(0, emptyProfile.path(resource[1]).size(), resource[1]);
            assertEquals(201, request("POST", base + "/" + resource[0], resource[2]).statusCode(), resource[0]);
            assertEquals(201, request("POST", "/api/v1/candidates/" + otherCandidateId + "/" + resource[0],
                    resource[2]).statusCode(), resource[0]);
        }
        assertEquals(201, request("POST", base + "/skills", "{\"skillName\":\"Spring\"}").statusCode());

        var response = request("GET", base + "/profile", null);
        assertEquals(200, response.statusCode(), response.body());
        JsonNode profile = json.readTree(response.body());
        for (String[] resource : related) {
            JsonNode expected = json.readTree(request("GET", base + "/" + resource[0], null).body());
            assertEquals(expected, profile.path(resource[1]), resource[1]);
            assertEquals(resource[0].equals("skills") ? 2 : 1, expected.size(), resource[0]);
            for (JsonNode child : expected) {
                assertEquals(candidateId, child.path("candidateId").asLong(), resource[0]);
            }
        }
        assertEquals(404, request("GET", "/api/v1/candidates/999999999/profile", null).statusCode());
    }

    @org.junit.jupiter.api.Test
    void createsAndMergesCompleteProfile() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        var created = request("POST", "/api/v1/candidates/profile", """
                {"fullName":"Complete Candidate","email":"%s","phone":"+12025550123",
                 "preferences":[{"preferredRoles":"Developer"}],
                 "locations":[{"locationName":"London"}],
                 "experience":[{"companyName":"Company","designation":"Developer","startDate":"2020-01-01"}],
                 "education":[{"institutionName":"University","degree":"BSc"}],
                 "skills":[{"skillName":"Java"}],"languages":[{"languageName":"English"}],
                 "recognitions":[{"title":"Certificate"}],
                 "onlineProfiles":[{"platformName":"GitHub","profileUrl":"https://example.com"}],
                 "attachments":[{"fileName":"resume.pdf","fileUrl":"https://example.com/resume.pdf"}],
                 "recommendations":[{"recommendationText":"Great colleague"}]}
                """.formatted(email));
        assertEquals(201, created.statusCode(), created.body());
        JsonNode profile = json.readTree(created.body());
        long id = profile.path("id").asLong();
        createdProfileIds.add(id);
        String base = "/api/v1/candidates/" + id;
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith(base + "/profile"));
        assertEquals("Complete Candidate", profile.path("fullName").asText());
        for (String field : new String[] {"preferences", "locations", "experience", "education", "skills",
                "languages", "recognitions", "onlineProfiles", "attachments", "recommendations"}) {
            assertEquals(1, profile.path(field).size(), field);
        }
        assertEquals(profile, json.readTree(request("GET", base + "/profile", null).body()));
        long skillId = profile.path("skills").get(0).path("id").asLong();
        var updated = request("PATCH", base + "/profile", """
                {"version":%d,"fullName":"Updated Candidate",
                 "skills":[{"id":%d,"proficiencyLevel":"Expert"},{"skillName":"Spring"}],
                 "languages":[]}
                """.formatted(profile.path("version").asLong(), skillId));
        assertEquals(200, updated.statusCode(), updated.body());
        JsonNode result = json.readTree(updated.body());
        assertEquals("Updated Candidate", result.path("fullName").asText());
        assertEquals(2, result.path("skills").size());
        assertEquals("Java", result.path("skills").get(0).path("skillName").asText());
        assertEquals("Expert", result.path("skills").get(0).path("proficiencyLevel").asText());
        assertEquals("Spring", result.path("skills").get(1).path("skillName").asText());
        assertEquals(1, result.path("languages").size());
        assertEquals(1, result.path("attachments").size());
    }

    @org.junit.jupiter.api.Test
    void profileWritesRollBackAndRejectInvalidOrForeignChildren() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        String newCandidate = "{\"fullName\":\"Rollback\",\"email\":\"" + email + "\",\"phone\":\"+12025550123\",";
        assertEquals(400, request("POST", "/api/v1/candidates/profile",
                newCandidate + "\"skills\":[{\"skillName\":\"Java\"}],\"languages\":[{\"languageName\":\"\"}]}").statusCode());
        assertFalse(candidates.existsByEmailIgnoreCase(email));
        assertEquals(400, request("POST", "/api/v1/candidates/profile",
                newCandidate + "\"skills\":[{\"id\":1,\"skillName\":\"Java\"}]}").statusCode());
        assertEquals(400, request("POST", "/api/v1/candidates/profile",
                newCandidate + "\"skills\":[{\"skillName\":\"Java\",\"candidateId\":1}]}").statusCode());
        assertEquals(400, request("POST", "/api/v1/candidates/profile",
                newCandidate + "\"skills\":[null]}").statusCode());
        assertFalse(candidates.existsByEmailIgnoreCase(email));

        String base = "/api/v1/candidates/" + candidateId;
        var skill = request("POST", base + "/skills", "{\"skillName\":\"Java\"}");
        long skillId = json.readTree(skill.body()).path("id").asLong();
        var foreign = request("POST", "/api/v1/candidates/" + otherCandidateId + "/skills", "{\"skillName\":\"Foreign\"}");
        long foreignId = json.readTree(foreign.body()).path("id").asLong();
        long version = candidates.findById(candidateId).orElseThrow().getVersion();
        assertEquals(400, request("PATCH", base + "/profile", "{\"skills\":[]}").statusCode());
        assertEquals(409, request("PATCH", base + "/profile", "{\"version\":" + (version + 1) + "}").statusCode());
        assertEquals(400, request("PATCH", base + "/profile", "{\"version\":" + version + ",\"skills\":null}").statusCode());
        assertEquals(400, request("PATCH", base + "/profile", "{\"version\":" + version + ",\"skills\":[{\"id\":null}]}").statusCode());
        assertEquals(400, request("PATCH", base + "/profile", "{\"version\":" + version + ",\"skills\":[{\"id\":1.5}]}").statusCode());
        var failed = request("PATCH", base + "/profile", """
                {"version":%d,"fullName":"Must Roll Back",
                 "skills":[{"id":%d,"skillName":"Changed"},{"id":%d,"skillName":"Forbidden"}]}
                """.formatted(version, skillId, foreignId));
        assertEquals(404, failed.statusCode(), failed.body());
        JsonNode result = json.readTree(request("GET", base + "/profile", null).body());
        assertEquals("Profile Test", result.path("fullName").asText());
        assertEquals(version, result.path("version").asLong());
        assertEquals("Java", result.path("skills").get(0).path("skillName").asText());
    }

    static Stream<Arguments> profileWriteResources() {
        return Stream.concat(resources(), Stream.of(
                Arguments.of("skills", "{\"skillName\":\"Java\"}", "skillName", "Spring"),
                Arguments.of("languages", "{\"languageName\":\"English\"}", "languageName", "French")));
    }

    @ParameterizedTest
    @MethodSource("profileWriteResources")
    void profilePatchUpdatesEachChildType(String resource, String body, String changedField, String value) throws Exception {
        String base = "/api/v1/candidates/" + candidateId;
        var created = request("POST", base + "/" + resource, body);
        assertEquals(201, created.statusCode(), created.body());
        long childId = json.readTree(created.body()).path("id").asLong();
        long version = candidates.findById(candidateId).orElseThrow().getVersion();
        String field = resource.equals("online-profiles") ? "onlineProfiles" : resource;
        var response = request("PATCH", base + "/profile",
                "{\"version\":" + version + ",\"" + field + "\":[{\"id\":" + childId
                        + ",\"" + changedField + "\":\"" + value + "\"}]}");
        assertEquals(200, response.statusCode(), response.body());
        assertEquals(value, json.readTree(response.body()).path(field).get(0).path(changedField).asText());
    }

    private long createCandidate() {
        Candidate candidate = new Candidate();
        candidate.setFullName("Profile Test");
        candidate.setEmail(UUID.randomUUID() + "@example.com");
        candidate.setPhone("+12025550123");
        return candidates.saveAndFlush(candidate).getId();
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
