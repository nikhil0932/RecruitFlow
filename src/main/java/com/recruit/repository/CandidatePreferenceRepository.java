package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidatePreference;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatePreferenceRepository extends JpaRepository<CandidatePreference, Long> {
    List<CandidatePreference> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidatePreference> findByIdAndCandidateId(Long id, Long candidateId);
}
