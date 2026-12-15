package com.recruit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:candidate-test.properties")
class CandidateFullTextH2Test {
    @LocalServerPort
    private int port;

    @Test
    void reportsThatMysqlFullTextIsUnavailableOnH2() throws Exception {
        var request = HttpRequest.newBuilder(URI.create(
                "http://localhost:" + port + "/api/v1/candidates/search?fullText=engineer")).GET().build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            assertEquals(501, client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
        }
    }
}
