package com.recruit.dto;

import com.recruit.model.CandidateRecognition;
import java.time.Instant;
import java.time.LocalDate;

public record CandidateRecognitionResponse(
        Long id, Long candidateId, String recognitionType, String title, String description, String issuerName, LocalDate issuedDate, LocalDate expiryDate, String credentialUrl, String certificateFileUrl, Boolean isVerified, Instant createdAt, Instant updatedAt) {
    public static CandidateRecognitionResponse from(CandidateRecognition entity) {
        return new CandidateRecognitionResponse(entity.getId(), entity.getCandidate().getId(), entity.getRecognitionType(), entity.getTitle(), entity.getDescription(), entity.getIssuerName(), entity.getIssuedDate(), entity.getExpiryDate(), entity.getCredentialUrl(), entity.getCertificateFileUrl(), entity.getIsVerified(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
