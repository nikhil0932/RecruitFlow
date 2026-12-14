package com.recruit.dto;

import com.recruit.model.CandidateRecommendation;
import java.time.Instant;

public record CandidateRecommendationResponse(
        Long id, Long candidateId, String recommendedBy, String recommendationText, String relationship, Integer rating, Boolean isVerified, Instant createdAt, Instant updatedAt) {
    public static CandidateRecommendationResponse from(CandidateRecommendation entity) {
        return new CandidateRecommendationResponse(entity.getId(), entity.getCandidate().getId(), entity.getRecommendedBy(), entity.getRecommendationText(), entity.getRelationship(), entity.getRating(), entity.getIsVerified(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
