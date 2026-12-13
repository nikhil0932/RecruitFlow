package com.recruit.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record CandidatePageResponse(
        List<CandidateResponse> items, int page, int size, long totalElements, int totalPages) {

    public static CandidatePageResponse from(Page<CandidateResponse> candidates) {
        return new CandidatePageResponse(candidates.getContent(), candidates.getNumber(), candidates.getSize(),
                candidates.getTotalElements(), candidates.getTotalPages());
    }
}
