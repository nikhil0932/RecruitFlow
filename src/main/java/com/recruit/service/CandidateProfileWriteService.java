package com.recruit.service;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.recruit.dto.CandidateAttachmentRequest;
import com.recruit.dto.CandidateEducationRequest;
import com.recruit.dto.CandidateExperienceRequest;
import com.recruit.dto.CandidateLanguageRequest;
import com.recruit.dto.CandidateLocationRequest;
import com.recruit.dto.CandidateOnlineProfileRequest;
import com.recruit.dto.CandidatePreferenceRequest;
import com.recruit.dto.CandidateProfileResponse;
import com.recruit.dto.CandidateRecognitionRequest;
import com.recruit.dto.CandidateRecommendationRequest;
import com.recruit.dto.CandidateRequest;
import com.recruit.dto.CandidateSkillRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class CandidateProfileWriteService {
    private static final List<String> COLLECTIONS = List.of("preferences", "locations", "experience", "education",
            "skills", "languages", "recognitions", "onlineProfiles", "attachments", "recommendations");

    private final CandidateService candidates;
    private final CandidateProfileService profiles;
    private final CandidatePreferenceService preferences;
    private final CandidateLocationService locations;
    private final CandidateExperienceService experience;
    private final CandidateEducationService education;
    private final CandidateSkillService skills;
    private final CandidateLanguageService languages;
    private final CandidateRecognitionService recognitions;
    private final CandidateOnlineProfileService onlineProfiles;
    private final CandidateAttachmentService attachments;
    private final CandidateRecommendationService recommendations;
    private final JsonMapper json;

    public CandidateProfileWriteService(CandidateService candidates, CandidateProfileService profiles,
            CandidatePreferenceService preferences, CandidateLocationService locations,
            CandidateExperienceService experience, CandidateEducationService education, CandidateSkillService skills,
            CandidateLanguageService languages, CandidateRecognitionService recognitions,
            CandidateOnlineProfileService onlineProfiles, CandidateAttachmentService attachments,
            CandidateRecommendationService recommendations, JsonMapper json) {
        this.candidates = candidates;
        this.profiles = profiles;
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
        this.json = json;
    }

    @Transactional
    public CandidateProfileResponse create(ObjectNode document) {
        var candidate = candidates.create(convert(candidateFields(document), CandidateRequest.class, "candidate"));
        applyCollections(candidate.id(), document, true);
        return profiles.get(candidate.id());
    }

    @Transactional
    public CandidateProfileResponse patch(Long id, ObjectNode document) {
        candidates.patch(id, candidateFields(document));
        applyCollections(id, document, false);
        return profiles.get(id);
    }

    private ObjectNode candidateFields(ObjectNode document) {
        ObjectNode candidate = document.deepCopy();
        COLLECTIONS.forEach(candidate::remove);
        return candidate;
    }

    private void applyCollections(Long id, ObjectNode document, boolean creating) {
        apply(document, "preferences", CandidatePreferenceRequest.class, creating,
                request -> preferences.create(id, request), (childId, changes) -> preferences.patch(id, childId, changes));
        apply(document, "locations", CandidateLocationRequest.class, creating,
                request -> locations.create(id, request), (childId, changes) -> locations.patch(id, childId, changes));
        apply(document, "experience", CandidateExperienceRequest.class, creating,
                request -> experience.create(id, request), (childId, changes) -> experience.patch(id, childId, changes));
        apply(document, "education", CandidateEducationRequest.class, creating,
                request -> education.create(id, request), (childId, changes) -> education.patch(id, childId, changes));
        apply(document, "skills", CandidateSkillRequest.class, creating,
                request -> skills.create(id, request), (childId, changes) -> skills.patch(id, childId, changes));
        apply(document, "languages", CandidateLanguageRequest.class, creating,
                request -> languages.create(id, request), (childId, changes) -> languages.patch(id, childId, changes));
        apply(document, "recognitions", CandidateRecognitionRequest.class, creating,
                request -> recognitions.create(id, request), (childId, changes) -> recognitions.patch(id, childId, changes));
        apply(document, "onlineProfiles", CandidateOnlineProfileRequest.class, creating,
                request -> onlineProfiles.create(id, request), (childId, changes) -> onlineProfiles.patch(id, childId, changes));
        apply(document, "attachments", CandidateAttachmentRequest.class, creating,
                request -> attachments.create(id, request), (childId, changes) -> attachments.patch(id, childId, changes));
        apply(document, "recommendations", CandidateRecommendationRequest.class, creating,
                request -> recommendations.create(id, request), (childId, changes) -> recommendations.patch(id, childId, changes));
    }

    private <T> void apply(ObjectNode document, String field, Class<T> requestType, boolean creating,
            Consumer<T> create, BiConsumer<Long, ObjectNode> patch) {
        JsonNode collection = document.get(field);
        if (collection == null) {
            return;
        }
        if (!collection.isArray()) {
            throw badRequest(field + " must be an array");
        }
        for (JsonNode value : collection) {
            if (!(value instanceof ObjectNode item)) {
                throw badRequest(field + " entries must be objects");
            }
            if (!item.has("id")) {
                create.accept(convert(item, requestType, field));
            } else {
                JsonNode childId = item.get("id");
                if (creating || !childId.isIntegralNumber() || !childId.canConvertToLong() || childId.longValue() <= 0) {
                    throw badRequest(field + " id must be a positive integer and is not allowed when creating a profile");
                }
                ObjectNode changes = item.deepCopy();
                changes.remove("id");
                patch.accept(childId.longValue(), changes);
            }
        }
    }

    private <T> T convert(ObjectNode node, Class<T> type, String field) {
        try {
            return json.treeToValue(node, type);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field + " data", exception);
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
