package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.CandidatePreference;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidatePreferenceRequest {
    private String preferredRoles;
    private BigDecimal minimumSalary;
    private BigDecimal maximumSalary;
    private Boolean willingToRelocate = false;
    @Setter(AccessLevel.NONE)
    private Integer noticePeriodDays;
    private LocalDate availableFromDate;

    @JsonSetter("noticePeriodDays")
    public void setNoticePeriodDays(JsonNode value) {
        if (value == null || value.isNull()) {
            noticePeriodDays = null;
        } else if (value.isIntegralNumber() && value.canConvertToInt()) {
            noticePeriodDays = value.intValue();
        } else {
            throw new IllegalArgumentException("noticePeriodDays must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only preference field: " + field);
    }

    public void applyTo(CandidatePreference entity) {
        entity.setPreferredRoles(preferredRoles == null ? null : preferredRoles.strip());
        entity.setMinimumSalary(minimumSalary);
        entity.setMaximumSalary(maximumSalary);
        entity.setWillingToRelocate(willingToRelocate);
        entity.setNoticePeriodDays(noticePeriodDays);
        entity.setAvailableFromDate(availableFromDate);
    }

    public static CandidatePreferenceRequest from(CandidatePreference entity) {
        CandidatePreferenceRequest request = new CandidatePreferenceRequest();
        request.preferredRoles = entity.getPreferredRoles();
        request.minimumSalary = entity.getMinimumSalary();
        request.maximumSalary = entity.getMaximumSalary();
        request.willingToRelocate = entity.getWillingToRelocate();
        request.noticePeriodDays = entity.getNoticePeriodDays();
        request.availableFromDate = entity.getAvailableFromDate();
        return request;
    }
}
