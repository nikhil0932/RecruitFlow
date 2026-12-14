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
import com.recruit.model.CandidateLanguage;
import com.recruit.repository.CandidateLanguageRepository;
import com.recruit.repository.CandidateRepository;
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
class CandidateLanguageApiTest {
    private final ObjectMapper json = new ObjectMapper();
    private final List<Long> candidateIds = new ArrayList<>();

    @LocalServerPort
    private int port;
    @Autowired
    private CandidateRepository candidates;
    @Autowired
    private CandidateLanguageRepository languages;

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
    void createsListsReadsPatchesAndDeletesLanguages() throws Exception {
        var created = request("POST", path(candidateId), """
                {"languageName":" English ","proficiencyLevel":"Fluent"}
                """);
        assertEquals(201, created.statusCode(), created.body());
        JsonNode language = json.readTree(created.body());
        long id = language.path("id").asLong();
        assertEquals(candidateId, language.path("candidateId").asLong());
        assertEquals("English", language.path("languageName").asText());
        assertEquals("Fluent", language.path("proficiencyLevel").asText());
        assertNotNull(language.get("createdAt").textValue());
        assertFalse(language.has("version"));
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith(path(candidateId) + "/" + id));
        var defaultLevel = request("POST", path(candidateId), """
                {"languageName":"Spanish"}
                """);
        assertEquals(201, defaultLevel.statusCode(), defaultLevel.body());
        assertEquals("Intermediate", json.readTree(defaultLevel.body()).path("proficiencyLevel").asText());

        var listResponse = request("GET", path(candidateId), null);
        assertEquals(200, listResponse.statusCode());
        JsonNode list = json.readTree(listResponse.body());
        assertTrue(list.isArray());
        assertEquals(2, list.size());
        assertEquals(id, list.get(0).path("id").asLong());
        assertEquals(200, request("GET", path(candidateId) + "/" + id, null).statusCode());
        var patched = request("PATCH", path(candidateId) + "/" + id, """
                {"proficiencyLevel":"Native"}
                """, "application/merge-patch+json");
        assertEquals(200, patched.statusCode(), patched.body());
        JsonNode updated = json.readTree(patched.body());
        assertEquals("English", updated.path("languageName").asText());
        assertEquals("Native", updated.path("proficiencyLevel").asText());
        assertEquals(language.path("createdAt"), updated.path("createdAt"));
        assertFalse(updated.has("version"));
        assertEquals(204, request("DELETE", path(candidateId) + "/" + id, null).statusCode());
        assertEquals(404, request("GET", path(candidateId) + "/" + id, null).statusCode());
    }

    @Test
    void validatesInputAndRejectsCrossCandidateAccess() throws Exception {
        for (String body : new String[] {
                "{\"languageName\":\" \"}", "{\"languageName\":null}", "{\"languageName\":\"English\",\"proficiencyLevel\":\"Expert\"}",
                "{\"languageName\":\"English\",\"proficiencyLevel\":null}", "{\"languageName\":\"English\",\"id\":null}",
                "{\"languageName\":\"English\",\"candidateId\":1}", "{\"languageName\":\"English\",\"version\":0}"}) {
            assertEquals(400, request("POST", path(candidateId), body).statusCode(), body);
        }
        assertEquals(404, request("POST", path(999999999L), "{\"languageName\":\"English\"}").statusCode());
        assertEquals(404, request("GET", path(999999999L), null).statusCode());
        var created = request("POST", path(candidateId), "{\"languageName\":\"English\"}");
        assertEquals(201, created.statusCode(), created.body());
        long id = json.readTree(created.body()).path("id").asLong();
        String otherPath = path(otherCandidateId) + "/" + id;
        assertEquals(404, request("GET", otherPath, null).statusCode());
        assertEquals(404, request("PATCH", otherPath, "{\"languageName\":\"French\"}").statusCode());
        assertEquals(404, request("DELETE", otherPath, null).statusCode());
        assertEquals(1, json.readTree(request("GET", path(candidateId), null).body()).size());
    }

    @Test
    void listsAllLanguagesInIdOrderWithoutIncludingOtherCandidates() throws Exception {
        var empty = request("GET", path(candidateId), null);
        assertEquals(200, empty.statusCode());
        JsonNode emptyList = json.readTree(empty.body());
        assertTrue(emptyList.isArray());
        assertEquals(0, emptyList.size());
        var candidate = candidates.findById(candidateId).orElseThrow();
        List<CandidateLanguage> entries = new ArrayList<>();
        for (int i = 0; i < 101; i++) {
            CandidateLanguage language = new CandidateLanguage();
            language.setCandidate(candidate);
            language.setLanguageName("Language " + i);
            entries.add(language);
        }
        languages.saveAllAndFlush(entries);
        var other = request("POST", path(otherCandidateId), "{\"languageName\":\"Other\"}");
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
    void validatesPartialUpdatesWithoutVersion() throws Exception {
        var created = request("POST", path(candidateId), "{\"languageName\":\"English\"}");
        long id = json.readTree(created.body()).path("id").asLong();
        String url = path(candidateId) + "/" + id;
        var updated = request("PATCH", url, "{\"proficiencyLevel\":\"Fluent\"}");
        assertEquals(200, updated.statusCode(), updated.body());
        for (String body : new String[] {"{\"version\":0}", "{\"languageName\":null}",
                "{\"proficiencyLevel\":null}", "{\"candidateId\":null}", "null", "[]"}) {
            assertEquals(400, request("PATCH", url, body).statusCode(), body);
        }
        assertEquals("English", json.readTree(request("GET", url, null).body()).path("languageName").asText());
    }

    @Test
    void deletingCandidateCascadesOnlyItsOwnLanguages() throws Exception {
        var first = request("POST", path(candidateId), "{\"languageName\":\"English\"}");
        var second = request("POST", path(otherCandidateId), "{\"languageName\":\"French\"}");
        long firstId = json.readTree(first.body()).path("id").asLong();
        long secondId = json.readTree(second.body()).path("id").asLong();
        long candidateVersion = candidates.findById(candidateId).orElseThrow().getVersion();
        assertEquals(204, request("DELETE", "/api/v1/candidates/" + candidateId + "?version=" + candidateVersion, null).statusCode());
        assertFalse(languages.existsById(firstId));
        assertTrue(languages.existsById(secondId));
    }

    @Test
    void oldCandidateRouteIsNoLongerAvailable() throws Exception {
        assertEquals(404, request("GET", "/api/candidates", null).statusCode());
    }

    private long createCandidate() {
        Candidate candidate = new Candidate();
        candidate.setFullName("Language Test");
        candidate.setEmail(UUID.randomUUID() + "@example.com");
        candidate.setPhone("+12025550123");
        long id = candidates.saveAndFlush(candidate).getId();
        candidateIds.add(id);
        return id;
    }

    private String path(long id) {
        return "/api/v1/candidates/" + id + "/languages";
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
