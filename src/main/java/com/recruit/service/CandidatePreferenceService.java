package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidatePreferenceRequest;
import com.recruit.dto.CandidatePreferenceResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidatePreference;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidatePreferenceRepository;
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
public class CandidatePreferenceService {
    private final CandidateRepository candidates;
    private final CandidatePreferenceRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidatePreferenceService(CandidateRepository candidates, CandidatePreferenceRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidatePreferenceResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidatePreferenceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidatePreferenceResponse get(Long candidateId, Long id) {
        return CandidatePreferenceResponse.from(find(candidateId, id));
    }

    public CandidatePreferenceResponse create(Long candidateId, CandidatePreferenceRequest request) {
        CandidatePreference entity = new CandidatePreference();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidatePreferenceResponse.from(records.saveAndFlush(entity));
    }

    public CandidatePreferenceResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidatePreference entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidatePreferenceRequest.from(entity));
        document.setAll(changes);
        CandidatePreferenceRequest request;
        try {
            request = json.treeToValue(document, CandidatePreferenceRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid preference patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidatePreferenceResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidatePreference find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate preference not found"));
    }

    private void validate(CandidatePreference entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
