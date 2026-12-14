package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.recruit.model.CandidateOnlineProfile;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CandidateOnlineProfileRequest {
    private String platformName;
    private String profileUrl;
    private String profileUsername;

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only onlineprofile field: " + field);
    }

    public void applyTo(CandidateOnlineProfile entity) {
        entity.setPlatformName(platformName == null ? null : platformName.strip());
        entity.setProfileUrl(profileUrl == null ? null : profileUrl.strip());
        entity.setProfileUsername(profileUsername == null ? null : profileUsername.strip());
    }

    public static CandidateOnlineProfileRequest from(CandidateOnlineProfile entity) {
        CandidateOnlineProfileRequest request = new CandidateOnlineProfileRequest();
        request.platformName = entity.getPlatformName();
        request.profileUrl = entity.getProfileUrl();
        request.profileUsername = entity.getProfileUsername();
        return request;
    }
}
