package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateLocationRequest;
import com.recruit.dto.CandidateLocationResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateLocation;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateLocationRepository;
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
public class CandidateLocationService {
    private final CandidateRepository candidates;
    private final CandidateLocationRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateLocationService(CandidateRepository candidates, CandidateLocationRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateLocationResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateLocationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateLocationResponse get(Long candidateId, Long id) {
        return CandidateLocationResponse.from(find(candidateId, id));
    }

    public CandidateLocationResponse create(Long candidateId, CandidateLocationRequest request) {
        CandidateLocation entity = new CandidateLocation();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidateLocationResponse.from(records.saveAndFlush(entity));
    }

    public CandidateLocationResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateLocation entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateLocationRequest.from(entity));
        document.setAll(changes);
        CandidateLocationRequest request;
        try {
            request = json.treeToValue(document, CandidateLocationRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid location patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidateLocationResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateLocation find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate location not found"));
    }

    private void validate(CandidateLocation entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
