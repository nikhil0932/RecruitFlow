package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.CandidateRecommendation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidateRecommendationRequest {
    private String recommendedBy;
    private String recommendationText;
    private String relationship = "Colleague";
    @Setter(AccessLevel.NONE)
    private Integer rating = 5;

    @JsonSetter("rating")
    public void setRating(JsonNode value) {
        if (value == null || value.isNull()) {
            rating = null;
        } else if (value.isIntegralNumber() && value.canConvertToInt()) {
            rating = value.intValue();
        } else {
            throw new IllegalArgumentException("rating must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only recommendation field: " + field);
    }

    public void applyTo(CandidateRecommendation entity) {
        entity.setRecommendedBy(recommendedBy == null ? null : recommendedBy.strip());
        entity.setRecommendationText(recommendationText == null ? null : recommendationText.strip());
        entity.setRelationship(relationship);
        entity.setRating(rating);
    }

    public static CandidateRecommendationRequest from(CandidateRecommendation entity) {
        CandidateRecommendationRequest request = new CandidateRecommendationRequest();
        request.recommendedBy = entity.getRecommendedBy();
        request.recommendationText = entity.getRecommendationText();
        request.relationship = entity.getRelationship();
        request.rating = entity.getRating();
        return request;
    }
}
