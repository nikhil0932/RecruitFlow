package com.recruit.dto;

import com.recruit.model.CandidatePreference;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record CandidatePreferenceResponse(
        Long id, Long candidateId, String preferredRoles, BigDecimal minimumSalary, BigDecimal maximumSalary, Boolean willingToRelocate, Integer noticePeriodDays, LocalDate availableFromDate, Instant createdAt, Instant updatedAt) {
    public static CandidatePreferenceResponse from(CandidatePreference entity) {
        return new CandidatePreferenceResponse(entity.getId(), entity.getCandidate().getId(), entity.getPreferredRoles(), entity.getMinimumSalary(), entity.getMaximumSalary(), entity.getWillingToRelocate(), entity.getNoticePeriodDays(), entity.getAvailableFromDate(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
