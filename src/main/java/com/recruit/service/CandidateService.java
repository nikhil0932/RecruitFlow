package com.recruit.service;

import java.util.Locale;
import java.util.Objects;

import com.recruit.dto.CandidatePageResponse;
import com.recruit.dto.CandidateRequest;
import com.recruit.dto.CandidateResponse;
import com.recruit.model.Candidate;
import com.recruit.repository.CandidateRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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

    public CandidateService(CandidateRepository repository, Validator validator, JsonMapper json) {
        this.repository = repository;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public CandidatePageResponse list(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be nonnegative and size must be between 1 and 100");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested page exceeds the supported database offset");
        }
        return CandidatePageResponse.from(repository.findAll(PageRequest.of(page, size, Sort.by("id")))
                .map(CandidateResponse::from));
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
