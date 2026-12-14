package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateRecognitionRequest;
import com.recruit.dto.CandidateRecognitionResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateRecognition;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateRecognitionRepository;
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
public class CandidateRecognitionService {
    private final CandidateRepository candidates;
    private final CandidateRecognitionRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateRecognitionService(CandidateRepository candidates, CandidateRecognitionRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateRecognitionResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateRecognitionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateRecognitionResponse get(Long candidateId, Long id) {
        return CandidateRecognitionResponse.from(find(candidateId, id));
    }

    public CandidateRecognitionResponse create(Long candidateId, CandidateRecognitionRequest request) {
        CandidateRecognition entity = new CandidateRecognition();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidateRecognitionResponse.from(records.saveAndFlush(entity));
    }

    public CandidateRecognitionResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateRecognition entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateRecognitionRequest.from(entity));
        document.setAll(changes);
        CandidateRecognitionRequest request;
        try {
            request = json.treeToValue(document, CandidateRecognitionRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid recognition patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidateRecognitionResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateRecognition find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate recognition not found"));
    }

    private void validate(CandidateRecognition entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
