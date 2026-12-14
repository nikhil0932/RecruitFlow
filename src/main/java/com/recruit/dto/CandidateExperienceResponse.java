package com.recruit.dto;

import com.recruit.model.CandidateExperience;
import java.time.Instant;
import java.time.LocalDate;

public record CandidateExperienceResponse(
        Long id, Long candidateId, String companyName, String designation, String employmentType, LocalDate startDate, LocalDate endDate, Boolean isCurrentJob, String jobDescription, String location, String technologiesUsed, Instant createdAt, Instant updatedAt) {
    public static CandidateExperienceResponse from(CandidateExperience entity) {
        return new CandidateExperienceResponse(entity.getId(), entity.getCandidate().getId(), entity.getCompanyName(), entity.getDesignation(), entity.getEmploymentType(), entity.getStartDate(), entity.getEndDate(), entity.getIsCurrentJob(), entity.getJobDescription(), entity.getLocation(), entity.getTechnologiesUsed(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
