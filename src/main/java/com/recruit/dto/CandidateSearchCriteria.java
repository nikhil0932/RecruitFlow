package com.recruit.dto;

public record CandidateSearchCriteria(String q, String skill, String location, Integer minExperience,
        Integer maxExperience, String preferredRole, Integer maxNoticePeriod) {
}
