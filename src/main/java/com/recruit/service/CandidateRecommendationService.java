package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateRecommendationRequest;
import com.recruit.dto.CandidateRecommendationResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateRecommendation;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateRecommendationRepository;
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
public class CandidateRecommendationService {
    private final CandidateRepository candidates;
    private final CandidateRecommendationRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateRecommendationService(CandidateRepository candidates, CandidateRecommendationRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateRecommendationResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateRecommendationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateRecommendationResponse get(Long candidateId, Long id) {
        return CandidateRecommendationResponse.from(find(candidateId, id));
    }

    public CandidateRecommendationResponse create(Long candidateId, CandidateRecommendationRequest request) {
        CandidateRecommendation entity = new CandidateRecommendation();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidateRecommendationResponse.from(records.saveAndFlush(entity));
    }

    public CandidateRecommendationResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateRecommendation entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateRecommendationRequest.from(entity));
        document.setAll(changes);
        CandidateRecommendationRequest request;
        try {
            request = json.treeToValue(document, CandidateRecommendationRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid recommendation patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidateRecommendationResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateRecommendation find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate recommendation not found"));
    }

    private void validate(CandidateRecommendation entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
