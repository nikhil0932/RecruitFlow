package com.recruit.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.recruit.model.Candidate;

public record CandidateResponse(
        Long id, Long version, String fullName, String email, String phone, String gender,
        String profilePictureUrl, Boolean emailVerified, Boolean phoneVerified,
        Instant emailVerifiedAt, Instant phoneVerifiedAt, Boolean willingToWork,
        Integer noticePeriodDays, Boolean willingToRelocate, Integer willingToTravelPercentage,
        String currentCompany, String currentDesignation, String currentLocation,
        BigDecimal currentSalary, String currentIndustry, BigDecimal minimumExpectedSalary,
        String preferredRole, Integer totalExperienceYears, String profileSummary,
        String resumeFileUrl, Instant createdAt, Instant updatedAt, Instant lastActiveAt) {

    public static CandidateResponse from(Candidate candidate) {
        return new CandidateResponse(
                candidate.getId(), candidate.getVersion(), candidate.getFullName(), candidate.getEmail(),
                candidate.getPhone(), candidate.getGender(), candidate.getProfilePictureUrl(),
                candidate.getEmailVerified(), candidate.getPhoneVerified(), candidate.getEmailVerifiedAt(),
                candidate.getPhoneVerifiedAt(), candidate.getWillingToWork(), candidate.getNoticePeriodDays(),
                candidate.getWillingToRelocate(), candidate.getWillingToTravelPercentage(),
                candidate.getCurrentCompany(), candidate.getCurrentDesignation(), candidate.getCurrentLocation(),
                candidate.getCurrentSalary(), candidate.getCurrentIndustry(), candidate.getMinimumExpectedSalary(),
                candidate.getPreferredRole(), candidate.getTotalExperienceYears(), candidate.getProfileSummary(),
                candidate.getResumeFileUrl(), candidate.getCreatedAt(), candidate.getUpdatedAt(), candidate.getLastActiveAt());
    }
}
