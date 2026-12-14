package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateLocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateLocationRepository extends JpaRepository<CandidateLocation, Long> {
    List<CandidateLocation> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateLocation> findByIdAndCandidateId(Long id, Long candidateId);
}
