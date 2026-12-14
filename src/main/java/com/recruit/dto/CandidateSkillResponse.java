package com.recruit.dto;

import java.time.Instant;

import com.recruit.model.CandidateSkill;

public record CandidateSkillResponse(Long id, Long candidateId, String skillName,
        String skillCategory, String proficiencyLevel, Integer yearsOfExperience, Boolean endorsed,
        Integer endorsementCount, Instant createdAt, Instant updatedAt) {
    public static CandidateSkillResponse from(CandidateSkill skill) {
        return new CandidateSkillResponse(skill.getId(), skill.getCandidate().getId(),
                skill.getSkillName(), skill.getSkillCategory(), skill.getProficiencyLevel(),
                skill.getYearsOfExperience(), skill.getEndorsed(), skill.getEndorsementCount(),
                skill.getCreatedAt(), skill.getUpdatedAt());
    }
}
