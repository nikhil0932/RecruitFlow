package com.recruit;

import java.sql.DriverManager;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlywayBaselineTest {
    @Test
    void existingCandidateWithoutVersionIsPreservedAndLanguagesAreAdded() throws Exception {
        String url = "jdbc:h2:mem:legacy-baseline;MODE=MySQL;DB_CLOSE_DELAY=-1";
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var statement = connection.createStatement()) {
            statement.execute("CREATE TABLE candidates (id BIGINT PRIMARY KEY, full_name VARCHAR(255) NOT NULL)");
            statement.execute("INSERT INTO candidates (id, full_name) VALUES (17, 'Existing Candidate')");
        }
        Flyway flyway = Flyway.configure().dataSource(url, "sa", "").baselineOnMigrate(true)
                .baselineVersion("1").load();
        flyway.migrate();
        flyway.migrate();
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var statement = connection.createStatement();
                var result = statement.executeQuery("SELECT full_name, version FROM candidates WHERE id = 17")) {
            assertTrue(result.next());
            assertEquals("Existing Candidate", result.getString("full_name"));
            assertEquals(0, result.getLong("version"));
        }
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var statement = connection.createStatement()) {
            statement.execute("INSERT INTO candidate_languages (candidate_id, language_name, proficiency_level, created_at) "
                    + "VALUES (17, 'English', 'Fluent', CURRENT_TIMESTAMP)");
            statement.execute("DELETE FROM candidates WHERE id = 17");
            try (var result = statement.executeQuery("SELECT COUNT(*) FROM candidate_languages")) {
                assertTrue(result.next());
                assertEquals(0, result.getInt(1));
            }
        }
    }

    @Test
    void removesOnlyChildVersionsFromExistingData() throws Exception {
        String url = "jdbc:h2:mem:child-version-migration;MODE=MySQL;DB_CLOSE_DELAY=-1";
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var statement = connection.createStatement()) {
            statement.execute("CREATE TABLE candidates (id BIGINT PRIMARY KEY, full_name VARCHAR(255) NOT NULL)");
            statement.execute("INSERT INTO candidates (id, full_name) VALUES (17, 'Existing Candidate')");
        }
        Flyway.configure().dataSource(url, "sa", "").baselineOnMigrate(true)
                .baselineVersion("1").target("4").load().migrate();
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var statement = connection.createStatement()) {
            statement.execute("UPDATE candidates SET version = 5 WHERE id = 17");
            statement.execute("INSERT INTO candidate_languages (id, candidate_id, version, language_name, proficiency_level, created_at) "
                    + "VALUES (1, 17, 7, 'English', 'Fluent', CURRENT_TIMESTAMP)");
            statement.execute("INSERT INTO candidate_skills (id, candidate_id, version, skill_name, proficiency_level, created_at, updated_at) "
                    + "VALUES (2, 17, 9, 'Java', 'Expert', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        }
        Flyway.configure().dataSource(url, "sa", "").baselineOnMigrate(true)
                .baselineVersion("1").load().migrate();
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var statement = connection.createStatement()) {
            try (var result = statement.executeQuery("SELECT version FROM candidates WHERE id = 17")) {
                assertTrue(result.next());
                assertEquals(5, result.getLong(1));
            }
            try (var result = statement.executeQuery("SELECT candidate_id, language_name FROM candidate_languages WHERE id = 1")) {
                assertTrue(result.next());
                assertEquals(17, result.getLong("candidate_id"));
                assertEquals("English", result.getString("language_name"));
            }
            try (var result = statement.executeQuery("SELECT candidate_id, skill_name FROM candidate_skills WHERE id = 2")) {
                assertTrue(result.next());
                assertEquals(17, result.getLong("candidate_id"));
                assertEquals("Java", result.getString("skill_name"));
            }
            try (var columns = connection.getMetaData().getColumns(null, "PUBLIC", "CANDIDATE_LANGUAGES", "VERSION")) {
                assertFalse(columns.next());
            }
            try (var columns = connection.getMetaData().getColumns(null, "PUBLIC", "CANDIDATE_SKILLS", "VERSION")) {
                assertFalse(columns.next());
            }
        }
    }
}
