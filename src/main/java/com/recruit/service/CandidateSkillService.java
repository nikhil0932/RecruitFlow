package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateSkillRequest;
import com.recruit.dto.CandidateSkillResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateSkill;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateSkillRepository;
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
public class CandidateSkillService {
    private final CandidateRepository candidates;
    private final CandidateSkillRepository skills;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateSkillService(CandidateRepository candidates, CandidateSkillRepository skills,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.skills = skills;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateSkillResponse> list(Long candidateId) {
        candidate(candidateId);
        return skills.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateSkillResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateSkillResponse get(Long candidateId, Long id) {
        return CandidateSkillResponse.from(find(candidateId, id));
    }

    public CandidateSkillResponse create(Long candidateId, CandidateSkillRequest request) {
        CandidateSkill skill = new CandidateSkill();
        skill.setCandidate(candidate(candidateId));
        request.applyTo(skill);
        validate(skill);
        return CandidateSkillResponse.from(skills.saveAndFlush(skill));
    }

    public CandidateSkillResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateSkill skill = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateSkillRequest.from(skill));
        document.setAll(changes);
        CandidateSkillRequest request;
        try {
            request = json.treeToValue(document, CandidateSkillRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid skill patch", exception);
        }
        request.applyTo(skill);
        validate(skill);
        skills.flush();
        return CandidateSkillResponse.from(skill);
    }

    public void delete(Long candidateId, Long id) {
        CandidateSkill skill = find(candidateId, id);
        skills.delete(skill);
        skills.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateSkill find(Long candidateId, Long id) {
        return skills.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate skill not found"));
    }

    private void validate(CandidateSkill skill) {
        var violations = validator.validate(skill);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
