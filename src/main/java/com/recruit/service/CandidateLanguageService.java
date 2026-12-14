package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateLanguageRequest;
import com.recruit.dto.CandidateLanguageResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateLanguage;
import com.recruit.repository.CandidateLanguageRepository;
import com.recruit.repository.CandidateRepository;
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
public class CandidateLanguageService {
    private final CandidateRepository candidates;
    private final CandidateLanguageRepository languages;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateLanguageService(CandidateRepository candidates, CandidateLanguageRepository languages,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.languages = languages;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateLanguageResponse> list(Long candidateId) {
        candidate(candidateId);
        return languages.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateLanguageResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateLanguageResponse get(Long candidateId, Long id) {
        return CandidateLanguageResponse.from(find(candidateId, id));
    }

    public CandidateLanguageResponse create(Long candidateId, CandidateLanguageRequest request) {
        CandidateLanguage language = new CandidateLanguage();
        language.setCandidate(candidate(candidateId));
        request.applyTo(language);
        validate(language);
        return CandidateLanguageResponse.from(languages.saveAndFlush(language));
    }

    public CandidateLanguageResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateLanguage language = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateLanguageRequest.from(language));
        document.setAll(changes);
        CandidateLanguageRequest request;
        try {
            request = json.treeToValue(document, CandidateLanguageRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid language patch", exception);
        }
        request.applyTo(language);
        validate(language);
        languages.flush();
        return CandidateLanguageResponse.from(language);
    }

    public void delete(Long candidateId, Long id) {
        CandidateLanguage language = find(candidateId, id);
        languages.delete(language);
        languages.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateLanguage find(Long candidateId, Long id) {
        return languages.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate language not found"));
    }

    private void validate(CandidateLanguage language) {
        var violations = validator.validate(language);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
