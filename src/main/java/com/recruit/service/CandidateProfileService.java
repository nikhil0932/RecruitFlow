package com.recruit.service;

import com.recruit.dto.CandidateAttachmentResponse;
import com.recruit.dto.CandidateEducationResponse;
import com.recruit.dto.CandidateExperienceResponse;
import com.recruit.dto.CandidateLanguageResponse;
import com.recruit.dto.CandidateLocationResponse;
import com.recruit.dto.CandidateOnlineProfileResponse;
import com.recruit.dto.CandidatePreferenceResponse;
import com.recruit.dto.CandidateProfileResponse;
import com.recruit.dto.CandidateRecognitionResponse;
import com.recruit.dto.CandidateRecommendationResponse;
import com.recruit.dto.CandidateResponse;
import com.recruit.dto.CandidateSkillResponse;
import com.recruit.repository.CandidateAttachmentRepository;
import com.recruit.repository.CandidateEducationRepository;
import com.recruit.repository.CandidateExperienceRepository;
import com.recruit.repository.CandidateLanguageRepository;
import com.recruit.repository.CandidateLocationRepository;
import com.recruit.repository.CandidateOnlineProfileRepository;
import com.recruit.repository.CandidatePreferenceRepository;
import com.recruit.repository.CandidateRecognitionRepository;
import com.recruit.repository.CandidateRecommendationRepository;
import com.recruit.repository.CandidateRepository;
import com.recruit.repository.CandidateSkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CandidateProfileService {
    private final CandidateRepository candidates;
    private final CandidatePreferenceRepository preferences;
    private final CandidateLocationRepository locations;
    private final CandidateExperienceRepository experience;
    private final CandidateEducationRepository education;
    private final CandidateSkillRepository skills;
    private final CandidateLanguageRepository languages;
    private final CandidateRecognitionRepository recognitions;
    private final CandidateOnlineProfileRepository onlineProfiles;
    private final CandidateAttachmentRepository attachments;
    private final CandidateRecommendationRepository recommendations;

    public CandidateProfileService(CandidateRepository candidates, CandidatePreferenceRepository preferences,
            CandidateLocationRepository locations, CandidateExperienceRepository experience,
            CandidateEducationRepository education, CandidateSkillRepository skills, CandidateLanguageRepository languages,
            CandidateRecognitionRepository recognitions, CandidateOnlineProfileRepository onlineProfiles,
            CandidateAttachmentRepository attachments, CandidateRecommendationRepository recommendations) {
        this.candidates = candidates;
        this.preferences = preferences;
        this.locations = locations;
        this.experience = experience;
        this.education = education;
        this.skills = skills;
        this.languages = languages;
        this.recognitions = recognitions;
        this.onlineProfiles = onlineProfiles;
        this.attachments = attachments;
        this.recommendations = recommendations;
    }

    public CandidateProfileResponse get(Long id) {
        var candidate = candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
        return new CandidateProfileResponse(
                CandidateResponse.from(candidate),
                preferences.findByCandidateIdOrderByIdAsc(id).stream().map(CandidatePreferenceResponse::from).toList(),
                locations.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateLocationResponse::from).toList(),
                experience.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateExperienceResponse::from).toList(),
                education.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateEducationResponse::from).toList(),
                skills.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateSkillResponse::from).toList(),
                languages.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateLanguageResponse::from).toList(),
                recognitions.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateRecognitionResponse::from).toList(),
                onlineProfiles.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateOnlineProfileResponse::from).toList(),
                attachments.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateAttachmentResponse::from).toList(),
                recommendations.findByCandidateIdOrderByIdAsc(id).stream().map(CandidateRecommendationResponse::from).toList());
    }
}
