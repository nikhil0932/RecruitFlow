package com.recruit.dto;

import com.recruit.model.CandidateEducation;
import java.time.Instant;

public record CandidateEducationResponse(
        Long id, Long candidateId, String institutionName, String degree, String majorField, Integer passingYear, String gradeScore, Instant createdAt, Instant updatedAt) {
    public static CandidateEducationResponse from(CandidateEducation entity) {
        return new CandidateEducationResponse(entity.getId(), entity.getCandidate().getId(), entity.getInstitutionName(), entity.getDegree(), entity.getMajorField(), entity.getPassingYear(), entity.getGradeScore(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
