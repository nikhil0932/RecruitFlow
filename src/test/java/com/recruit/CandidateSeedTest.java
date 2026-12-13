package com.recruit;

import com.recruit.config.DevelopmentCandidateSeeder;
import com.recruit.repository.CandidateRepository;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("dev")
@TestPropertySource(locations = "classpath:candidate-test.properties",
        properties = "spring.datasource.url=jdbc:h2:mem:candidate-seed;MODE=MySQL;DB_CLOSE_DELAY=-1")
@Transactional
class CandidateSeedTest {
    @Autowired
    private CandidateRepository repository;

    @Autowired
    private DevelopmentCandidateSeeder seeder;

    @Autowired
    private Validator validator;

    @Test
    void seedsCompleteValidProfilesWithoutNullOrBlankFields() {
        assertEquals(2, repository.count());
        for (var candidate : repository.findAll()) {
            assertTrue(validator.validate(candidate).isEmpty());
            var profile = new BeanWrapperImpl(candidate);
            for (var property : profile.getPropertyDescriptors()) {
                if (property.getName().equals("class")) {
                    continue;
                }
                Object value = profile.getPropertyValue(property.getName());
                assertNotNull(value, candidate.getEmail() + ": " + property.getName());
                if (value instanceof String text) {
                    assertFalse(text.isBlank(), candidate.getEmail() + ": " + property.getName());
                }
            }
            assertTrue(candidate.getEmailVerified());
            assertTrue(candidate.getPhoneVerified());
            assertTrue(candidate.getMinimumExpectedSalary().compareTo(candidate.getCurrentSalary()) > 0);
        }
    }

    @Test
    void seedsOnlyMissingExamplesWithoutOverwritingExistingCandidates() {
        assertEquals(2, repository.count());
        var existing = repository.findAll().getFirst();
        existing.setFullName("Edited locally");
        repository.saveAndFlush(existing);

        seeder.run(new DefaultApplicationArguments());
        assertEquals(2, repository.count());
        assertEquals("Edited locally", repository.findById(existing.getId()).orElseThrow().getFullName());

        repository.delete(existing);
        repository.flush();
        seeder.run(new DefaultApplicationArguments());
        assertEquals(2, repository.count());
        assertTrue(repository.existsByEmailIgnoreCase(existing.getEmail()));
    }
}
