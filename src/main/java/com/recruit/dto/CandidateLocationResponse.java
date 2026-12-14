package com.recruit.dto;

import com.recruit.model.CandidateLocation;
import java.time.Instant;

public record CandidateLocationResponse(
        Long id, Long candidateId, String locationName, Boolean isCurrentLocation, Integer preferenceOrder, Instant createdAt) {
    public static CandidateLocationResponse from(CandidateLocation entity) {
        return new CandidateLocationResponse(entity.getId(), entity.getCandidate().getId(), entity.getLocationName(), entity.getIsCurrentLocation(), entity.getPreferenceOrder(), entity.getCreatedAt());
    }
}
