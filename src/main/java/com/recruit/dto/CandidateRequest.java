package com.recruit.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.Candidate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidateRequest {
    private String fullName;
    private String email;
    private String phone;
    private String gender = "Prefer not to say";
    private String profilePictureUrl;
    private Boolean willingToWork = true;
    private Integer noticePeriodDays = 30;
    private Boolean willingToRelocate = false;
    private Integer willingToTravelPercentage = 0;
    private String currentCompany;
    private String currentDesignation;
    private String currentLocation;
    private BigDecimal currentSalary;
    private String currentIndustry;
    private BigDecimal minimumExpectedSalary;
    private String preferredRole;
    private Integer totalExperienceYears;
    private String profileSummary;
    private String resumeFileUrl;

    @Setter(AccessLevel.NONE)
    private Long version;

    @JsonSetter("version")
    public void setVersion(JsonNode value) {
        if (value == null || value.isNull()) {
            version = null;
        } else if (value.isIntegralNumber() && value.canConvertToLong()) {
            version = value.longValue();
        } else {
            throw new IllegalArgumentException("version must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only candidate field: " + field);
    }

    public void applyTo(Candidate candidate) {
        candidate.setFullName(fullName);
        candidate.setEmail(email);
        candidate.setPhone(phone);
        candidate.setGender(gender);
        candidate.setProfilePictureUrl(profilePictureUrl);
        candidate.setWillingToWork(willingToWork);
        candidate.setNoticePeriodDays(noticePeriodDays);
        candidate.setWillingToRelocate(willingToRelocate);
        candidate.setWillingToTravelPercentage(willingToTravelPercentage);
        candidate.setCurrentCompany(currentCompany);
        candidate.setCurrentDesignation(currentDesignation);
        candidate.setCurrentLocation(currentLocation);
        candidate.setCurrentSalary(currentSalary);
        candidate.setCurrentIndustry(currentIndustry);
        candidate.setMinimumExpectedSalary(minimumExpectedSalary);
        candidate.setPreferredRole(preferredRole);
        candidate.setTotalExperienceYears(totalExperienceYears);
        candidate.setProfileSummary(profileSummary);
        candidate.setResumeFileUrl(resumeFileUrl);
    }

    public static CandidateRequest from(Candidate candidate) {
        CandidateRequest request = new CandidateRequest();
        request.fullName = candidate.getFullName();
        request.email = candidate.getEmail();
        request.phone = candidate.getPhone();
        request.gender = candidate.getGender();
        request.profilePictureUrl = candidate.getProfilePictureUrl();
        request.willingToWork = candidate.getWillingToWork();
        request.noticePeriodDays = candidate.getNoticePeriodDays();
        request.willingToRelocate = candidate.getWillingToRelocate();
        request.willingToTravelPercentage = candidate.getWillingToTravelPercentage();
        request.currentCompany = candidate.getCurrentCompany();
        request.currentDesignation = candidate.getCurrentDesignation();
        request.currentLocation = candidate.getCurrentLocation();
        request.currentSalary = candidate.getCurrentSalary();
        request.currentIndustry = candidate.getCurrentIndustry();
        request.minimumExpectedSalary = candidate.getMinimumExpectedSalary();
        request.preferredRole = candidate.getPreferredRole();
        request.totalExperienceYears = candidate.getTotalExperienceYears();
        request.profileSummary = candidate.getProfileSummary();
        request.resumeFileUrl = candidate.getResumeFileUrl();
        request.version = candidate.getVersion();
        return request;
    }
}
