package com.recruit.service;

import java.util.Locale;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

import com.recruit.dto.CandidatePageResponse;
import com.recruit.dto.CandidateRequest;
import com.recruit.dto.CandidateResponse;
import com.recruit.dto.CandidateSearchCriteria;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateSkill;
import com.recruit.repository.CandidateRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
@Transactional
public class CandidateService {
    private final CandidateRepository repository;
    private final Validator validator;
    private final JsonMapper json;
    private final JdbcTemplate jdbc;

    public CandidateService(CandidateRepository repository, Validator validator, JsonMapper json, JdbcTemplate jdbc) {
        this.repository = repository;
        this.validator = validator;
        this.json = json;
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public CandidatePageResponse list(int page, int size) {
        return CandidatePageResponse.from(repository.findAll(pageRequest(page, size))
                .map(CandidateResponse::from));
    }

    @Transactional(readOnly = true)
    public CandidatePageResponse search(CandidateSearchCriteria filters, int page, int size) {
        PageRequest pageRequest = pageRequest(page, size);
        String keyword = searchText(filters.q(), "q");
        String fullText = searchText(filters.fullText(), "fullText");
        if (fullText != null && !Boolean.TRUE.equals(jdbc.execute(
                (ConnectionCallback<Boolean>) connection -> "MySQL".equalsIgnoreCase(
                        connection.getMetaData().getDatabaseProductName())))) {
            throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Full-text search requires MySQL");
        }
        List<String> skills = filters.skills() == null ? List.of()
                : filters.skills().stream().map(skill -> searchText(skill, "skill")).distinct().toList();
        String location = searchText(filters.location(), "location");
        String preferredRole = searchText(filters.preferredRole(), "preferredRole");
        if ((filters.minExperience() != null && filters.minExperience() < 0)
                || (filters.maxExperience() != null && filters.maxExperience() < 0)
                || (filters.maxNoticePeriod() != null && filters.maxNoticePeriod() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Experience and notice period must be nonnegative");
        }
        if (filters.minExperience() != null && filters.maxExperience() != null
                && filters.minExperience() > filters.maxExperience()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minExperience cannot exceed maxExperience");
        }
        Specification<Candidate> specification = (root, query, builder) -> {
            var conditions = new ArrayList<Predicate>();
            if (keyword != null) {
                String pattern = containsPattern(keyword);
                conditions.add(builder.or(builder.like(builder.lower(root.get("fullName")), pattern, '!'),
                        builder.like(builder.lower(root.get("email")), pattern, '!')));
            }
            if (fullText != null) {
                conditions.add(builder.greaterThan(
                        builder.function("candidate_full_text", Double.class,
                                root.get("fullName"), root.get("email"), builder.literal(fullText)),
                        0.0));
            }
            if (location != null) {
                conditions.add(builder.like(builder.lower(root.get("currentLocation")), containsPattern(location), '!'));
            }
            if (preferredRole != null) {
                conditions.add(builder.like(builder.lower(root.get("preferredRole")), containsPattern(preferredRole), '!'));
            }
            if (filters.minExperience() != null) {
                conditions.add(builder.greaterThanOrEqualTo(root.get("totalExperienceYears"), filters.minExperience()));
            }
            if (filters.maxExperience() != null) {
                conditions.add(builder.lessThanOrEqualTo(root.get("totalExperienceYears"), filters.maxExperience()));
            }
            if (filters.maxNoticePeriod() != null) {
                conditions.add(builder.lessThanOrEqualTo(root.get("noticePeriodDays"), filters.maxNoticePeriod()));
            }
            for (String skill : skills) {
                var matchingSkills = query.subquery(Long.class);
                var skillRoot = matchingSkills.from(CandidateSkill.class);
                matchingSkills.select(skillRoot.get("id")).where(
                        builder.equal(skillRoot.get("candidate").get("id"), root.get("id")),
                        builder.equal(builder.lower(skillRoot.get("skillName")), skill));
                conditions.add(builder.exists(matchingSkills));
            }
            return builder.and(conditions.toArray(Predicate[]::new));
        };
        return CandidatePageResponse.from(repository.findAll(specification, pageRequest).map(CandidateResponse::from));
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be nonnegative and size must be between 1 and 100");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested page exceeds the supported database offset");
        }
        return PageRequest.of(page, size, Sort.by("id"));
    }

    private String searchText(String value, String field) {
        if (value == null) {
            return null;
        }
        String text = value.strip();
        if (text.isEmpty() || text.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must contain between 1 and 255 characters");
        }
        return text.toLowerCase(Locale.ROOT);
    }

    private String containsPattern(String value) {
        return "%" + value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    @Transactional(readOnly = true)
    public CandidateResponse get(Long id) {
        return CandidateResponse.from(find(id));
    }

    private Candidate find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    public CandidateResponse create(CandidateRequest request) {
        if (request.getVersion() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "version must not be supplied when creating a candidate");
        }
        Candidate candidate = prepare(request);
        if (repository.existsByEmailIgnoreCase(candidate.getEmail())) {
            throw duplicateEmail();
        }
        return CandidateResponse.from(repository.saveAndFlush(candidate));
    }

    public CandidateResponse update(Long id, CandidateRequest request) {
        requireVersion(request.getVersion());
        Candidate existing = find(id);
        checkVersion(existing, request.getVersion());
        return updateExisting(existing, request);
    }

    public CandidateResponse patch(Long id, ObjectNode changes) {
        if (changes == null || !changes.hasNonNull("version")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "version is required");
        }
        Candidate existing = find(id);
        ObjectNode document = json.valueToTree(CandidateRequest.from(existing));
        document.setAll(changes);
        CandidateRequest request;
        try {
            request = json.treeToValue(document, CandidateRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid candidate patch", exception);
        }
        requireVersion(request.getVersion());
        checkVersion(existing, request.getVersion());
        return updateExisting(existing, request);
    }

    private CandidateResponse updateExisting(Candidate existing, CandidateRequest request) {
        Candidate candidate = prepare(request);
        if (repository.existsByEmailIgnoreCaseAndIdNot(candidate.getEmail(), existing.getId())) {
            throw duplicateEmail();
        }
        boolean emailChanged = !Objects.equals(existing.getEmail(), candidate.getEmail());
        boolean phoneChanged = !Objects.equals(existing.getPhone(), candidate.getPhone());
        request.applyTo(existing);
        normalize(existing);
        if (emailChanged) {
            existing.setEmailVerified(false);
            existing.setEmailVerifiedAt(null);
        }
        if (phoneChanged) {
            existing.setPhoneVerified(false);
            existing.setPhoneVerifiedAt(null);
        }
        repository.flush();
        return CandidateResponse.from(existing);
    }

    public void delete(Long id, Long version) {
        requireVersion(version);
        Candidate candidate = find(id);
        checkVersion(candidate, version);
        repository.delete(candidate);
        repository.flush();
    }

    private Candidate prepare(CandidateRequest request) {
        Candidate candidate = new Candidate();
        request.applyTo(candidate);
        normalize(candidate);
        var violations = validator.validate(candidate);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return candidate;
    }

    private void normalize(Candidate candidate) {
        if (candidate.getFullName() != null) {
            candidate.setFullName(candidate.getFullName().strip());
        }
        if (candidate.getEmail() != null) {
            candidate.setEmail(candidate.getEmail().toLowerCase(Locale.ROOT));
        }
    }

    private void requireVersion(Long version) {
        if (version == null || version < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A nonnegative integer version is required");
        }
    }

    private void checkVersion(Candidate candidate, Long version) {
        if (!Objects.equals(candidate.getVersion(), version)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Candidate has changed; reload it and retry with the latest version");
        }
    }

    private ResponseStatusException duplicateEmail() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "A candidate with this email already exists");
    }
}
