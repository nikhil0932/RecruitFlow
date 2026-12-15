package com.recruit.dto;

import java.util.List;

public record CandidateSearchCriteria(String q, String fullText, List<String> skills, String location, Integer minExperience,
        Integer maxExperience, String preferredRole, Integer maxNoticePeriod) {
}
