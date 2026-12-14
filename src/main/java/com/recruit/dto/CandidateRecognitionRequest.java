package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.recruit.model.CandidateRecognition;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CandidateRecognitionRequest {
    private String recognitionType = "Certification";
    private String title;
    private String description;
    private String issuerName;
    private LocalDate issuedDate;
    private LocalDate expiryDate;
    private String credentialUrl;
    private String certificateFileUrl;

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only recognition field: " + field);
    }

    public void applyTo(CandidateRecognition entity) {
        entity.setRecognitionType(recognitionType);
        entity.setTitle(title == null ? null : title.strip());
        entity.setDescription(description == null ? null : description.strip());
        entity.setIssuerName(issuerName == null ? null : issuerName.strip());
        entity.setIssuedDate(issuedDate);
        entity.setExpiryDate(expiryDate);
        entity.setCredentialUrl(credentialUrl == null ? null : credentialUrl.strip());
        entity.setCertificateFileUrl(certificateFileUrl == null ? null : certificateFileUrl.strip());
    }

    public static CandidateRecognitionRequest from(CandidateRecognition entity) {
        CandidateRecognitionRequest request = new CandidateRecognitionRequest();
        request.recognitionType = entity.getRecognitionType();
        request.title = entity.getTitle();
        request.description = entity.getDescription();
        request.issuerName = entity.getIssuerName();
        request.issuedDate = entity.getIssuedDate();
        request.expiryDate = entity.getExpiryDate();
        request.credentialUrl = entity.getCredentialUrl();
        request.certificateFileUrl = entity.getCertificateFileUrl();
        return request;
    }
}
