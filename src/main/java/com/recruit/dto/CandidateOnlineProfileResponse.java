package com.recruit.dto;

import com.recruit.model.CandidateOnlineProfile;
import java.time.Instant;

public record CandidateOnlineProfileResponse(
        Long id, Long candidateId, String platformName, String profileUrl, String profileUsername, Boolean isVerified, Instant createdAt, Instant updatedAt) {
    public static CandidateOnlineProfileResponse from(CandidateOnlineProfile entity) {
        return new CandidateOnlineProfileResponse(entity.getId(), entity.getCandidate().getId(), entity.getPlatformName(), entity.getProfileUrl(), entity.getProfileUsername(), entity.getIsVerified(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
