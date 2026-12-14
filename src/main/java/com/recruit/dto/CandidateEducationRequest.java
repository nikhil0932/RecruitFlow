package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.CandidateEducation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidateEducationRequest {
    private String institutionName;
    private String degree;
    private String majorField;
    @Setter(AccessLevel.NONE)
    private Integer passingYear;
    private String gradeScore;

    @JsonSetter("passingYear")
    public void setPassingYear(JsonNode value) {
        if (value == null || value.isNull()) {
            passingYear = null;
        } else if (value.isIntegralNumber() && value.canConvertToInt()) {
            passingYear = value.intValue();
        } else {
            throw new IllegalArgumentException("passingYear must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only education field: " + field);
    }

    public void applyTo(CandidateEducation entity) {
        entity.setInstitutionName(institutionName == null ? null : institutionName.strip());
        entity.setDegree(degree == null ? null : degree.strip());
        entity.setMajorField(majorField == null ? null : majorField.strip());
        entity.setPassingYear(passingYear);
        entity.setGradeScore(gradeScore == null ? null : gradeScore.strip());
    }

    public static CandidateEducationRequest from(CandidateEducation entity) {
        CandidateEducationRequest request = new CandidateEducationRequest();
        request.institutionName = entity.getInstitutionName();
        request.degree = entity.getDegree();
        request.majorField = entity.getMajorField();
        request.passingYear = entity.getPassingYear();
        request.gradeScore = entity.getGradeScore();
        return request;
    }
}
