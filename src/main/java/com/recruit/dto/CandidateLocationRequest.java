package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.CandidateLocation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidateLocationRequest {
    private String locationName;
    private Boolean isCurrentLocation = false;
    @Setter(AccessLevel.NONE)
    private Integer preferenceOrder = 0;

    @JsonSetter("preferenceOrder")
    public void setPreferenceOrder(JsonNode value) {
        if (value == null || value.isNull()) {
            preferenceOrder = null;
        } else if (value.isIntegralNumber() && value.canConvertToInt()) {
            preferenceOrder = value.intValue();
        } else {
            throw new IllegalArgumentException("preferenceOrder must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only location field: " + field);
    }

    public void applyTo(CandidateLocation entity) {
        entity.setLocationName(locationName == null ? null : locationName.strip());
        entity.setIsCurrentLocation(isCurrentLocation);
        entity.setPreferenceOrder(preferenceOrder);
    }

    public static CandidateLocationRequest from(CandidateLocation entity) {
        CandidateLocationRequest request = new CandidateLocationRequest();
        request.locationName = entity.getLocationName();
        request.isCurrentLocation = entity.getIsCurrentLocation();
        request.preferenceOrder = entity.getPreferenceOrder();
        return request;
    }
}
