package com.recruit.service;

import java.util.List;

import com.recruit.dto.CandidateAttachmentRequest;
import com.recruit.dto.CandidateAttachmentResponse;
import com.recruit.model.Candidate;
import com.recruit.model.CandidateAttachment;
import com.recruit.repository.CandidateAttachmentRepository;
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
public class CandidateAttachmentService {
    private final CandidateRepository candidates;
    private final CandidateAttachmentRepository attachments;
    private final Validator validator;
    private final JsonMapper json;

    public CandidateAttachmentService(CandidateRepository candidates, CandidateAttachmentRepository attachments,
            Validator validator, JsonMapper json) {
        this.candidates = candidates;
        this.attachments = attachments;
        this.validator = validator;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public List<CandidateAttachmentResponse> list(Long candidateId) {
        candidate(candidateId);
        return attachments.findByCandidateIdOrderByIdAsc(candidateId).stream()
                .map(CandidateAttachmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateAttachmentResponse get(Long candidateId, Long id) {
        return CandidateAttachmentResponse.from(find(candidateId, id));
    }

    public CandidateAttachmentResponse create(Long candidateId, CandidateAttachmentRequest request) {
        CandidateAttachment attachment = new CandidateAttachment();
        attachment.setCandidate(candidate(candidateId));
        request.applyTo(attachment);
        validate(attachment);
        return CandidateAttachmentResponse.from(attachments.saveAndFlush(attachment));
    }

    public CandidateAttachmentResponse patch(Long candidateId, Long id, ObjectNode changes) {
        CandidateAttachment attachment = find(candidateId, id);
        ObjectNode document = json.valueToTree(CandidateAttachmentRequest.from(attachment));
        document.setAll(changes);
        CandidateAttachmentRequest request;
        try {
            request = json.treeToValue(document, CandidateAttachmentRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid attachment patch", exception);
        }
        request.applyTo(attachment);
        validate(attachment);
        attachments.flush();
        return CandidateAttachmentResponse.from(attachment);
    }

    public void delete(Long candidateId, Long id) {
        attachments.delete(find(candidateId, id));
        attachments.flush();
    }

    private Candidate candidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private CandidateAttachment find(Long candidateId, Long id) {
        return attachments.findByIdAndCandidateId(id, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate attachment not found"));
    }

    private void validate(CandidateAttachment attachment) {
        var violations = validator.validate(attachment);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
