package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.recruit.model.CandidateLanguage;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CandidateLanguageRequest {
    private String languageName;
    private String proficiencyLevel = "Intermediate";

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only language field: " + field);
    }

    public void applyTo(CandidateLanguage language) {
        language.setLanguageName(languageName == null ? null : languageName.strip());
        language.setProficiencyLevel(proficiencyLevel);
    }

    public static CandidateLanguageRequest from(CandidateLanguage language) {
        CandidateLanguageRequest request = new CandidateLanguageRequest();
        request.languageName = language.getLanguageName();
        request.proficiencyLevel = language.getProficiencyLevel();
        return request;
    }
}
