package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateEducationRequest;
import com.recruit.dto.CandidateEducationResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateEducation;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateEducationRepository;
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
public class CandidateEducationService {
    private final CandidateRepository candidates;
    private final CandidateEducationRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateEducationService(CandidateRepository candidates, CandidateEducationRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateEducationResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateEducationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateEducationResponse get(Long candidateId, Long id) {
        return CandidateEducationResponse.from(find(candidateId, id));
    }

    public CandidateEducationResponse create(Long candidateId, CandidateEducationRequest request) {
        CandidateEducation entity = new CandidateEducation();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidateEducationResponse.from(records.saveAndFlush(entity));
    }

    public CandidateEducationResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateEducation entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateEducationRequest.from(entity));
        document.setAll(changes);
        CandidateEducationRequest request;
        try {
            request = json.treeToValue(document, CandidateEducationRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid education patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidateEducationResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateEducation find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate education not found"));
    }

    private void validate(CandidateEducation entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
