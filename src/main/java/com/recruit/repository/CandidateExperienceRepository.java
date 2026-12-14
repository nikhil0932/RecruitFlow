package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateExperience;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateExperienceRepository extends JpaRepository<CandidateExperience, Long> {
    List<CandidateExperience> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateExperience> findByIdAndCandidateId(Long id, Long candidateId);
}
