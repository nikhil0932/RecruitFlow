package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRecommendationRepository extends JpaRepository<CandidateRecommendation, Long> {
    List<CandidateRecommendation> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateRecommendation> findByIdAndCandidateId(Long id, Long candidateId);
}
