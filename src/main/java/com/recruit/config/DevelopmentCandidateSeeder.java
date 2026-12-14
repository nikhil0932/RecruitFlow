package com.recruit.config;

import java.math.BigDecimal;
import java.time.Instant;

import com.recruit.model.Candidate;
import com.recruit.model.CandidateLanguage;
import com.recruit.model.CandidateSkill;
import com.recruit.repository.CandidateLanguageRepository;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateSkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev & !test")
public class DevelopmentCandidateSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DevelopmentCandidateSeeder.class);
    private final CandidateRepository repository;
    private final CandidateLanguageRepository languages;
    private final CandidateSkillRepository skills;

    public DevelopmentCandidateSeeder(CandidateRepository repository, CandidateLanguageRepository languages,
            CandidateSkillRepository skills) {
        this.repository = repository;
        this.languages = languages;
        this.skills = skills;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int created = 0;
        created += seed(javaDeveloper());
        created += seed(qaEngineer());
        seedLanguage("ada@example.com", "English", "Native");
        seedLanguage("ada@example.com", "Spanish", "Intermediate");
        seedLanguage("sam@example.com", "English", "Fluent");
        seedLanguage("sam@example.com", "Spanish", "Native");
        seedSkill("ada@example.com", "Java", "Programming", "Advanced", 4);
        seedSkill("ada@example.com", "Spring Boot", "Framework", "Advanced", 3);
        seedSkill("sam@example.com", "API Testing", "Testing", "Advanced", 3);
        seedSkill("sam@example.com", "JUnit", "Testing", "Intermediate", 2);
        log.info("Development candidate seed completed: {} candidates created", created);
    }

    private void seedSkill(String email, String name, String category, String proficiency, int years) {
        Candidate candidate = repository.findByEmailIgnoreCase(email).orElseThrow();
        if (!skills.existsByCandidateIdAndSkillNameIgnoreCase(candidate.getId(), name)) {
            CandidateSkill skill = new CandidateSkill();
            skill.setCandidate(candidate);
            skill.setSkillName(name);
            skill.setSkillCategory(category);
            skill.setProficiencyLevel(proficiency);
            skill.setYearsOfExperience(years);
            skills.save(skill);
        }
    }

    private void seedLanguage(String email, String name, String proficiency) {
        Candidate candidate = repository.findByEmailIgnoreCase(email).orElseThrow();
        if (!languages.existsByCandidateIdAndLanguageNameIgnoreCase(candidate.getId(), name)) {
            CandidateLanguage language = new CandidateLanguage();
            language.setCandidate(candidate);
            language.setLanguageName(name);
            language.setProficiencyLevel(proficiency);
            languages.save(language);
        }
    }

    private int seed(Candidate candidate) {
        if (repository.existsByEmailIgnoreCase(candidate.getEmail())) {
            return 0;
        }
        repository.save(candidate);
        return 1;
    }

    private Candidate javaDeveloper() {
        Candidate candidate = sampleProfile("Ada Morgan", "ada", "+12025550101");
        candidate.setGender("Female");
        candidate.setCurrentCompany("Example Cloud Systems");
        candidate.setCurrentDesignation("Software Engineer");
        candidate.setCurrentLocation("Seattle, WA");
        candidate.setCurrentSalary(new BigDecimal("110000.00"));
        candidate.setCurrentIndustry("Cloud Software");
        candidate.setMinimumExpectedSalary(new BigDecimal("130000.00"));
        candidate.setPreferredRole("Senior Java Developer");
        candidate.setTotalExperienceYears(4);
        candidate.setNoticePeriodDays(30);
        candidate.setWillingToRelocate(true);
        candidate.setWillingToTravelPercentage(20);
        candidate.setProfileSummary("Java and Spring Boot developer with four years building REST APIs "
                + "and MySQL-backed cloud services. Seeking a senior backend role. Salary figures are annual USD.");
        return candidate;
    }

    private Candidate qaEngineer() {
        Candidate candidate = sampleProfile("Sam Rivera", "sam", "+12025550102");
        candidate.setGender("Other");
        candidate.setCurrentCompany("Example Quality Labs");
        candidate.setCurrentDesignation("QA Automation Engineer");
        candidate.setCurrentLocation("Austin, TX");
        candidate.setCurrentSalary(new BigDecimal("75000.00"));
        candidate.setCurrentIndustry("Software Testing");
        candidate.setMinimumExpectedSalary(new BigDecimal("90000.00"));
        candidate.setPreferredRole("Senior QA Engineer");
        candidate.setTotalExperienceYears(3);
        candidate.setNoticePeriodDays(14);
        candidate.setWillingToRelocate(false);
        candidate.setWillingToTravelPercentage(10);
        candidate.setProfileSummary("QA engineer with three years of API testing and browser automation "
                + "using JUnit and Playwright. Interested in remote testing roles. Salary figures are annual USD.");
        return candidate;
    }

    private Candidate sampleProfile(String name, String alias, String phone) {
        Candidate candidate = new Candidate();
        candidate.setFullName(name);
        candidate.setEmail(alias + "@example.com");
        candidate.setPhone(phone);
        candidate.setProfilePictureUrl("https://example.com/demo/profiles/" + alias + ".png");
        candidate.setResumeFileUrl("https://example.com/demo/resumes/" + alias + ".pdf");
        candidate.setEmailVerified(true);
        candidate.setPhoneVerified(true);
        candidate.setEmailVerifiedAt(Instant.parse("2026-11-02T09:00:00Z"));
        candidate.setPhoneVerifiedAt(Instant.parse("2026-11-02T09:15:00Z"));
        candidate.setWillingToWork(true);
        candidate.setLastActiveAt(Instant.parse("2026-12-12T15:30:00Z"));
        return candidate;
    }
}
