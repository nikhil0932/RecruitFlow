package com.recruit;

import java.math.BigDecimal;
import java.util.UUID;

import com.recruit.model.Candidate;
import com.recruit.repository.CandidateRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
@Transactional
class CandidateMySqlTest {
    @Autowired
    private CandidateRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void persistsAndUpdatesCandidateInMySqlTestDatabase() {
        assertEquals("recruit_flow_test", entityManager.createNativeQuery("SELECT DATABASE()", String.class)
                .getSingleResult());
        Candidate candidate = new Candidate();
        candidate.setFullName("MySQL Example");
        candidate.setEmail(UUID.randomUUID() + "@example.com");
        candidate.setPhone("+12025550104");
        candidate.setCurrentSalary(new BigDecimal("123456.78"));
        repository.saveAndFlush(candidate);
        Long id = candidate.getId();
        entityManager.clear();

        Candidate stored = repository.findById(id).orElseThrow();
        assertEquals(new BigDecimal("123456.78"), stored.getCurrentSalary());
        assertEquals("Prefer not to say", stored.getGender());
        assertNotNull(stored.getCreatedAt());
        stored.setFullName("Updated in MySQL");
        repository.flush();
        entityManager.clear();
        assertEquals("Updated in MySQL", repository.findById(id).orElseThrow().getFullName());

        repository.deleteById(id);
        repository.flush();
        assertTrue(repository.findById(id).isEmpty());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentUpdatesAndDeletesCannotOverwriteANewerCommit() {
        Candidate candidate = new Candidate();
        candidate.setFullName("Concurrent Example");
        candidate.setEmail(UUID.randomUUID() + "@example.com");
        candidate.setPhone("+12025550104");
        Long id = repository.saveAndFlush(candidate).getId();
        TransactionTemplate first = new TransactionTemplate(transactionManager);
        TransactionTemplate second = new TransactionTemplate(transactionManager);
        second.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        try {
            for (boolean deleting : new boolean[] {false, true}) {
                String winner = deleting ? "Concurrent delete winner" : "Concurrent update winner";
                assertThrows(OptimisticLockingFailureException.class, () ->
                        first.executeWithoutResult(status -> {
                            Candidate stale = repository.findById(id).orElseThrow();
                            second.executeWithoutResult(other -> {
                                Candidate latest = repository.findById(id).orElseThrow();
                                latest.setFullName(winner);
                                repository.flush();
                            });
                            if (deleting) {
                                repository.delete(stale);
                            } else {
                                stale.setFullName("Stale edit");
                            }
                            repository.flush();
                        }));
                assertEquals(winner, repository.findById(id).orElseThrow().getFullName());
            }
        } finally {
            repository.deleteById(id);
        }
    }
}
