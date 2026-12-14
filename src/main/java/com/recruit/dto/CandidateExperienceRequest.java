package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.recruit.model.CandidateExperience;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CandidateExperienceRequest {
    private String companyName;
    private String designation;
    private String employmentType = "Full-time";
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrentJob = false;
    private String jobDescription;
    private String location;
    private String technologiesUsed;

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only experience field: " + field);
    }

    public void applyTo(CandidateExperience entity) {
        entity.setCompanyName(companyName == null ? null : companyName.strip());
        entity.setDesignation(designation == null ? null : designation.strip());
        entity.setEmploymentType(employmentType);
        entity.setStartDate(startDate);
        entity.setEndDate(endDate);
        entity.setIsCurrentJob(isCurrentJob);
        entity.setJobDescription(jobDescription == null ? null : jobDescription.strip());
        entity.setLocation(location == null ? null : location.strip());
        entity.setTechnologiesUsed(technologiesUsed == null ? null : technologiesUsed.strip());
    }

    public static CandidateExperienceRequest from(CandidateExperience entity) {
        CandidateExperienceRequest request = new CandidateExperienceRequest();
        request.companyName = entity.getCompanyName();
        request.designation = entity.getDesignation();
        request.employmentType = entity.getEmploymentType();
        request.startDate = entity.getStartDate();
        request.endDate = entity.getEndDate();
        request.isCurrentJob = entity.getIsCurrentJob();
        request.jobDescription = entity.getJobDescription();
        request.location = entity.getLocation();
        request.technologiesUsed = entity.getTechnologiesUsed();
        return request;
    }
}
