package com.recruit.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

public record CandidateProfileResponse(
        @JsonUnwrapped CandidateResponse candidate,
        List<CandidatePreferenceResponse> preferences,
        List<CandidateLocationResponse> locations,
        List<CandidateExperienceResponse> experience,
        List<CandidateEducationResponse> education,
        List<CandidateSkillResponse> skills,
        List<CandidateLanguageResponse> languages,
        List<CandidateRecognitionResponse> recognitions,
        List<CandidateOnlineProfileResponse> onlineProfiles,
        List<CandidateAttachmentResponse> attachments,
        List<CandidateRecommendationResponse> recommendations) {
}
