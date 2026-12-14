package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.CandidateSkill;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidateSkillRequest {
    private String skillName;
    private String skillCategory;
    private String proficiencyLevel = "Intermediate";

    @Setter(AccessLevel.NONE)
    private Integer yearsOfExperience;

    @JsonSetter("yearsOfExperience")
    public void setYearsOfExperience(JsonNode value) {
        if (value == null || value.isNull()) {
            yearsOfExperience = null;
        } else if (value.isIntegralNumber() && value.canConvertToInt()) {
            yearsOfExperience = value.intValue();
        } else {
            throw new IllegalArgumentException("yearsOfExperience must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only skill field: " + field);
    }

    public void applyTo(CandidateSkill skill) {
        skill.setSkillName(skillName == null ? null : skillName.strip());
        skill.setSkillCategory(skillCategory == null ? null : skillCategory.strip());
        skill.setProficiencyLevel(proficiencyLevel);
        skill.setYearsOfExperience(yearsOfExperience);
    }

    public static CandidateSkillRequest from(CandidateSkill skill) {
        CandidateSkillRequest request = new CandidateSkillRequest();
        request.skillName = skill.getSkillName();
        request.skillCategory = skill.getSkillCategory();
        request.proficiencyLevel = skill.getProficiencyLevel();
        request.yearsOfExperience = skill.getYearsOfExperience();
        return request;
    }
}
