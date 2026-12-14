package com.recruit.dto;

import java.time.Instant;

import com.recruit.model.CandidateLanguage;

public record CandidateLanguageResponse(
        Long id, Long candidateId, String languageName, String proficiencyLevel, Instant createdAt) {
    public static CandidateLanguageResponse from(CandidateLanguage language) {
        return new CandidateLanguageResponse(language.getId(), language.getCandidate().getId(),
                language.getLanguageName(), language.getProficiencyLevel(), language.getCreatedAt());
    }
}
