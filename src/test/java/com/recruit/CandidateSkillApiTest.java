package com.recruit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateSkill;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateSkillRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:candidate-test.properties")
class CandidateSkillApiTest {
    private final ObjectMapper json = new ObjectMapper();
    private final List<Long> candidateIds = new ArrayList<>();

    @LocalServerPort
    private int port;
    @Autowired
    private CandidateRepository candidates;
    @Autowired
    private CandidateSkillRepository skills;
    private long candidateId;
    private long otherCandidateId;

    @BeforeEach
    void setUp() {
        candidateId = createCandidate();
        otherCandidateId = createCandidate();
    }

    @AfterEach
    void cleanUp() {
        candidates.deleteAllById(candidateIds);
    }

    @Test
    void createsListsReadsPatchesAndDeletesSkills() throws Exception {
        var created = request("POST", path(candidateId), """
                {"skillName":" Java ","skillCategory":"Programming","proficiencyLevel":"Advanced","yearsOfExperience":4}
                """);
        assertEquals(201, created.statusCode(), created.body());
        JsonNode skill = json.readTree(created.body());
        assertFalse(skill.has("version"));
        long id = skill.path("id").asLong();
        assertEquals(candidateId, skill.path("candidateId").asLong());
        assertEquals("Java", skill.path("skillName").asText());
        assertFalse(skill.path("endorsed").asBoolean());
        assertEquals(0, skill.path("endorsementCount").asInt());
        assertNotNull(skill.get("createdAt").textValue());
        assertEquals(skill.path("createdAt"), skill.path("updatedAt"));
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith(path(candidateId) + "/" + id));
        var second = request("POST", path(candidateId), "{\"skillName\":\"SQL\"}");
        assertEquals(201, second.statusCode(), second.body());
        assertEquals("Intermediate", json.readTree(second.body()).path("proficiencyLevel").asText());

        var listResponse = request("GET", path(candidateId), null);
        assertEquals(200, listResponse.statusCode());
        JsonNode list = json.readTree(listResponse.body());
        assertTrue(list.isArray());
        assertEquals(2, list.size());
        assertEquals(id, list.get(0).path("id").asLong());
        assertEquals(200, request("GET", path(candidateId) + "/" + id, null).statusCode());
        var patched = request("PATCH", path(candidateId) + "/" + id, """
                {"skillCategory":null,"proficiencyLevel":"Expert"}
                """, "application/merge-patch+json");
        assertEquals(200, patched.statusCode(), patched.body());
        JsonNode updated = json.readTree(patched.body());
        assertEquals("Java", updated.path("skillName").asText());
        assertTrue(updated.path("skillCategory").isNull());
        assertEquals("Expert", updated.path("proficiencyLevel").asText());
        assertEquals(4, updated.path("yearsOfExperience").asInt());
        assertEquals(skill.path("createdAt"), updated.path("createdAt"));
        assertFalse(updated.has("version"));
        assertEquals(204, request("DELETE", path(candidateId) + "/" + id, null).statusCode());
        assertEquals(404, request("GET", path(candidateId) + "/" + id, null).statusCode());
    }

    @Test
    void validatesFieldsAndCandidateOwnership() throws Exception {
        for (String body : new String[] {
                "{\"skillName\":\" \"}", "{\"skillName\":null}", "{\"skillName\":\"Java\",\"proficiencyLevel\":\"Fluent\"}",
                "{\"skillName\":\"Java\",\"proficiencyLevel\":null}", "{\"skillName\":\"Java\",\"yearsOfExperience\":-1}",
                "{\"skillName\":\"Java\",\"yearsOfExperience\":1.5}", "{\"skillName\":\"Java\",\"yearsOfExperience\":\"2\"}",
                "{\"skillName\":\"Java\",\"yearsOfExperience\":2147483648}",
                "{\"skillName\":\"Java\",\"candidateId\":1}", "{\"skillName\":\"Java\",\"endorsed\":true}",
                "{\"skillName\":\"Java\",\"endorsementCount\":1}", "{\"skillName\":\"Java\",\"version\":0}"}) {
            assertEquals(400, request("POST", path(candidateId), body).statusCode(), body);
        }
        assertEquals(404, request("POST", path(999999999L), "{\"skillName\":\"Java\"}").statusCode());
        assertEquals(404, request("GET", path(999999999L), null).statusCode());
        var created = request("POST", path(candidateId), "{\"skillName\":\"Java\"}");
        assertEquals(201, created.statusCode(), created.body());
        long id = json.readTree(created.body()).path("id").asLong();
        String otherPath = path(otherCandidateId) + "/" + id;
        assertEquals(404, request("GET", otherPath, null).statusCode());
        assertEquals(404, request("PATCH", otherPath, "{\"skillName\":\"SQL\"}").statusCode());
        assertEquals(404, request("DELETE", otherPath, null).statusCode());

        String url = path(candidateId) + "/" + id;
        var updated = request("PATCH", url, "{\"proficiencyLevel\":\"Expert\"}");
        assertEquals(200, updated.statusCode(), updated.body());
        for (String body : new String[] {"{\"version\":0}", "{\"skillName\":null}", "{\"proficiencyLevel\":null}",
                "{\"yearsOfExperience\":-1}", "{\"yearsOfExperience\":1.5}", "{\"endorsed\":true}", "null", "[]"}) {
            assertEquals(400, request("PATCH", url, body).statusCode(), body);
        }
        assertEquals("Java", json.readTree(request("GET", url, null).body()).path("skillName").asText());
    }

    @Test
    void listsAllSkillsInIdOrderWithoutIncludingOtherCandidates() throws Exception {
        var empty = request("GET", path(candidateId), null);
        assertEquals(200, empty.statusCode());
        JsonNode emptyList = json.readTree(empty.body());
        assertTrue(emptyList.isArray());
        assertEquals(0, emptyList.size());
        var candidate = candidates.findById(candidateId).orElseThrow();
        List<CandidateSkill> entries = new ArrayList<>();
        for (int i = 0; i < 101; i++) {
            CandidateSkill skill = new CandidateSkill();
            skill.setCandidate(candidate);
            skill.setSkillName("Skill " + i);
            entries.add(skill);
        }
        skills.saveAllAndFlush(entries);
        var other = request("POST", path(otherCandidateId), "{\"skillName\":\"Other\"}");
        assertEquals(201, other.statusCode(), other.body());

        var response = request("GET", path(candidateId), null);
        assertEquals(200, response.statusCode());
        JsonNode result = json.readTree(response.body());
        assertTrue(result.isArray());
        assertEquals(101, result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(candidateId, result.get(i).path("candidateId").asLong());
            if (i > 0) {
                assertTrue(result.get(i - 1).path("id").asLong() < result.get(i).path("id").asLong());
            }
        }
    }

    @Test
    void deletingCandidateCascadesOnlyItsSkills() throws Exception {
        var first = request("POST", path(candidateId), "{\"skillName\":\"Java\"}");
        var second = request("POST", path(otherCandidateId), "{\"skillName\":\"SQL\"}");
        long firstId = json.readTree(first.body()).path("id").asLong();
        long secondId = json.readTree(second.body()).path("id").asLong();
        long version = candidates.findById(candidateId).orElseThrow().getVersion();
        assertEquals(204, request("DELETE", "/api/v1/candidates/" + candidateId + "?version=" + version, null).statusCode());
        assertFalse(skills.existsById(firstId));
        assertTrue(skills.existsById(secondId));
    }

    private long createCandidate() {
        Candidate candidate = new Candidate();
        candidate.setFullName("Skill Test");
        candidate.setEmail(UUID.randomUUID() + "@example.com");
        candidate.setPhone("+12025550123");
        long id = candidates.saveAndFlush(candidate).getId();
        candidateIds.add(id);
        return id;
    }

    private String path(long id) {
        return "/api/v1/candidates/" + id + "/skills";
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        return request(method, path, body, "application/json");
    }

    private HttpResponse<String> request(String method, String path, String body, String contentType) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", contentType)
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
