package com.recruit;

import com.recruit.model.Candidate;
import com.recruit.repository.CandidateRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:candidate-test.properties",
        properties = "spring.datasource.url=jdbc:h2:mem:candidate-repository;MODE=MySQL;DB_CLOSE_DELAY=-1")
@Transactional
class CandidateRepositoryTest {
    @Autowired
    private CandidateRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsDefaultsAndMaintainsAuditTimestampsOnUpdate() {
        Candidate candidate = candidate("repository@example.com");
        repository.saveAndFlush(candidate);
        Long id = candidate.getId();
        var createdAt = candidate.getCreatedAt();
        entityManager.clear();

        Candidate stored = repository.findById(id).orElseThrow();
        assertEquals("Prefer not to say", stored.getGender());
        assertEquals(30, stored.getNoticePeriodDays());
        assertTrue(stored.getWillingToWork());
        assertFalse(stored.getEmailVerified());
        stored.setFullName("Updated");
        repository.flush();
        entityManager.clear();

        Candidate updated = repository.findById(id).orElseThrow();
        assertEquals("Updated", updated.getFullName());
        assertEquals(createdAt.getEpochSecond(), updated.getCreatedAt().getEpochSecond());
        assertFalse(updated.getUpdatedAt().isBefore(updated.getCreatedAt()));
    }

    @Test
    void databaseRejectsDuplicateEmailEvenWhenServiceIsBypassed() {
        repository.saveAndFlush(candidate("unique@example.com"));
        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(candidate("unique@example.com")));
    }

    private Candidate candidate(String email) {
        Candidate candidate = new Candidate();
        candidate.setFullName("Repository Example");
        candidate.setEmail(email);
        candidate.setPhone("+12025550103");
        return candidate;
    }
}
