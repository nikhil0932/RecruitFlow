package com.recruit;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles(value = "test", inheritProfiles = false)
@TestPropertySource(inheritLocations = false, properties = {
        "spring.datasource.url=${DB_TEST_URL:jdbc:mysql://localhost:3306/recruit_flow_test?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}",
        "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect",
        "spring.jpa.hibernate.ddl-auto=validate"
})
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
class CandidateMySqlApiTest extends CandidateApiTest {
    @Test
    void fullTextSearchMatchesWordsAndCombinesWithOtherFilters() throws Exception {
        JsonNode first = createSearchCandidate("""
                {"fullName":"Zebracorn Engineer","email":"first@example.com","phone":"+12025550101",
                 "currentLocation":"London","skills":[{"skillName":"Java"}]}
                """);
        JsonNode second = createSearchCandidate("""
                {"fullName":"Other Candidate","email":"zebracorn@example.com","phone":"+12025550101",
                 "currentLocation":"York","skills":[{"skillName":"Java"}]}
                """);
        createSearchCandidate("""
                {"fullName":"Zebracornish Developer","email":"third@example.com","phone":"+12025550101",
                 "currentLocation":"London","skills":[{"skillName":"Spring"}]}
                """);

        JsonNode page1 = search("/search?fullText=zebracorn&page=0&size=1");
        JsonNode page2 = search("/search?fullText=ZEBRACORN&page=1&size=1");
        assertEquals(2, page1.path("totalElements").asInt());
        assertEquals(2, page1.path("totalPages").asInt());
        assertEquals(first.path("id"), page1.path("items").get(0).path("id"));
        assertEquals(second.path("id"), page2.path("items").get(0).path("id"));
        assertEquals(1, search("/search?fullText=zebracorn&skill=Java&location=London").path("totalElements").asInt());
        assertEquals(0, search("/search?fullText=zebracorn&skill=Spring").path("totalElements").asInt());
        assertEquals(1, search("/search?fullText=zebracorn&q=first%40example").path("totalElements").asInt());
        assertEquals(3, search("/search?q=zebracorn").path("totalElements").asInt());
        assertEquals(400, request("GET", "/search?fullText=%20", null).statusCode());
        var updated = request("PATCH", "/" + first.path("id").asLong(),
                "{\"version\":" + first.path("version").asLong() + ",\"fullName\":\"Sapphire Engineer\"}");
        assertEquals(200, updated.statusCode(), updated.body());
        assertEquals(1, search("/search?fullText=zebracorn").path("totalElements").asInt());
        assertEquals(1, search("/search?fullText=sapphire").path("totalElements").asInt());
    }
}
