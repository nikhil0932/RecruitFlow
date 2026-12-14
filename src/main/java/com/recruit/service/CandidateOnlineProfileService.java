package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateOnlineProfileRequest;
import com.recruit.dto.CandidateOnlineProfileResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateOnlineProfile;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateOnlineProfileRepository;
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
public class CandidateOnlineProfileService {
    private final CandidateRepository candidates;
    private final CandidateOnlineProfileRepository records;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateOnlineProfileService(CandidateRepository candidates, CandidateOnlineProfileRepository records,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.records = records;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateOnlineProfileResponse> list(Long candidateId) {
        candidate(candidateId);
        return records.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateOnlineProfileResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateOnlineProfileResponse get(Long candidateId, Long id) {
        return CandidateOnlineProfileResponse.from(find(candidateId, id));
    }

    public CandidateOnlineProfileResponse create(Long candidateId, CandidateOnlineProfileRequest request) {
        CandidateOnlineProfile entity = new CandidateOnlineProfile();
        entity.setCandidate(candidate(candidateId));
        request.applyTo(entity);
        validate(entity);
        return CandidateOnlineProfileResponse.from(records.saveAndFlush(entity));
    }

    public CandidateOnlineProfileResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateOnlineProfile entity = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateOnlineProfileRequest.from(entity));
        document.setAll(changes);
        CandidateOnlineProfileRequest request;
        try {
            request = json.treeToValue(document, CandidateOnlineProfileRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid onlineprofile patch", exception);
        }
        request.applyTo(entity);
        validate(entity);
        records.flush();
        return CandidateOnlineProfileResponse.from(entity);
    }

    public void delete(Long candidateId, Long id) {
        records.delete(find(candidateId, id));
        records.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateOnlineProfile find(Long candidateId, Long id) {
        return records.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate onlineprofile not found"));
    }

    private void validate(CandidateOnlineProfile entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
