package com.recruit;

import java.util.UUID;
import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
class FlywayMySqlMigrationTest {
    @Autowired
    private DataSource dataSource;

    @Test
    void migratesFreshAndExistingDatabasesWithoutLosingExistingRows() throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            try (var database = statement.executeQuery("SELECT DATABASE()")) {
                assertTrue(database.next());
                assertEquals("recruit_flow_test", database.getString(1), "Migration tests require the dedicated test database");
            }
            String suffix = UUID.randomUUID().toString().replace("-", "");
            String fresh = "rf_fresh_" + suffix;
            String legacy = "rf_legacy_" + suffix;
            boolean freshCreated = false;
            boolean legacyCreated = false;
            try {
                statement.execute("CREATE DATABASE `" + fresh + "`");
                freshCreated = true;
                statement.execute("CREATE DATABASE `" + legacy + "`");
                legacyCreated = true;
                statement.execute("CREATE TABLE `" + legacy + "`.candidates LIKE recruit_flow_test.candidates");
                statement.execute("ALTER TABLE `" + legacy + "`.candidates DROP COLUMN version");
                statement.execute("ALTER TABLE `" + legacy + "`.candidates DROP INDEX idx_candidates_fulltext");
                statement.execute("INSERT INTO `" + legacy + "`.candidates "
                        + "(full_name,email,phone,gender,email_verified,phone_verified,willing_to_work,"
                        + "notice_period_days,willing_to_relocate,willing_to_travel_percentage,created_at,updated_at) "
                        + "VALUES ('Existing Candidate','migration@example.com','+12025550123','Other',"
                        + "false,false,true,30,false,0,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)");

                Flyway.configure().dataSource(dataSource).schemas(fresh).defaultSchema(fresh)
                        .baselineOnMigrate(true).baselineVersion("1").target("4").load().migrate();
                statement.execute("INSERT INTO `" + fresh + "`.candidates "
                        + "(id,version,full_name,email,phone,gender,email_verified,phone_verified,willing_to_work,"
                        + "notice_period_days,willing_to_relocate,willing_to_travel_percentage,created_at,updated_at) "
                        + "VALUES (17,5,'Fresh Candidate','fresh@example.com','+12025550123','Other',"
                        + "false,false,true,30,false,0,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)");
                statement.execute("INSERT INTO `" + fresh + "`.candidate_languages "
                        + "(id,candidate_id,version,language_name,proficiency_level,created_at) "
                        + "VALUES (1,17,7,'English','Fluent',CURRENT_TIMESTAMP)");
                statement.execute("INSERT INTO `" + fresh + "`.candidate_skills "
                        + "(id,candidate_id,version,skill_name,proficiency_level,created_at,updated_at) "
                        + "VALUES (2,17,9,'Java','Expert',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)");
                migrate(fresh);
                migrate(legacy);
                migrate(legacy);
                try (var row = statement.executeQuery("SELECT full_name, version FROM `" + legacy + "`.candidates")) {
                    assertTrue(row.next());
                    assertEquals("Existing Candidate", row.getString("full_name"));
                    assertEquals(0, row.getLong("version"));
                    assertFalse(row.next());
                }
                try (var row = statement.executeQuery("SELECT COUNT(*) FROM `" + legacy
                        + "`.candidates WHERE MATCH(full_name, email) AGAINST ('Existing' IN NATURAL LANGUAGE MODE)")) {
                    assertTrue(row.next());
                    assertEquals(1, row.getInt(1));
                }
                try (var row = statement.executeQuery("SELECT version FROM `" + fresh + "`.candidates")) {
                    assertTrue(row.next());
                    assertEquals(5, row.getLong(1));
                }
                try (var row = statement.executeQuery("SELECT candidate_id, language_name FROM `" + fresh + "`.candidate_languages")) {
                    assertTrue(row.next());
                    assertEquals(17, row.getLong(1));
                    assertEquals("English", row.getString(2));
                }
                try (var row = statement.executeQuery("SELECT candidate_id, skill_name FROM `" + fresh + "`.candidate_skills")) {
                    assertTrue(row.next());
                    assertEquals(17, row.getLong(1));
                    assertEquals("Java", row.getString(2));
                }
                try (var row = statement.executeQuery("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = '"
                        + fresh + "' AND table_name IN ('candidate_languages','candidate_skills') AND column_name = 'version'")) {
                    assertTrue(row.next());
                    assertEquals(0, row.getInt(1));
                }
                try (var row = statement.executeQuery("SELECT COUNT(*) FROM `" + legacy + "`.candidate_languages")) {
                    assertTrue(row.next());
                    assertEquals(0, row.getInt(1));
                }
            } finally {
                try {
                    if (legacyCreated) {
                        statement.execute("DROP DATABASE `" + legacy + "`");
                    }
                } finally {
                    if (freshCreated) {
                        statement.execute("DROP DATABASE `" + fresh + "`");
                    }
                }
            }
        }
    }

    private void migrate(String schema) {
        Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .baselineOnMigrate(true).baselineVersion("1").load().migrate();
    }
}
