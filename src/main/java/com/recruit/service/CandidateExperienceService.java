package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateExperienceRequest;
import com.recruit.dto.CandidateExperienceResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateExperience;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateExperienceRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
@Transactional
public class CandidateExperienceService {
    private final CandidateRepository candidates;
    private final CandidateExperienceRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateExperienceService(CandidateRepository candidates, CandidateExperienceRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateExperienceResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateExperienceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateExperienceResponse get(Long candidateId, Long id) {
        return CandidateExperienceResponse.from(find(candidateId, id));
    }

    public CandidateExperienceResponse create(Long candidateId, CandidateExperienceRequest request) {
        CandidateExperience entity = new CandidateExperience();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidateExperienceResponse.from(records.saveAndFlush(entity));
    }

    public CandidateExperienceResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateExperience entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateExperienceRequest.from(entity));
        document.setAll(changes);
        CandidateExperienceRequest request;
        try {
            request = json.treeToValue(document, CandidateExperienceRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid experience patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidateExperienceResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateExperience find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate experience not found"));
    }

    private void validate(CandidateExperience entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
