package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateEducation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateEducationRepository extends JpaRepository<CandidateEducation, Long> {
    List<CandidateEducation> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateEducation> findByIdAndCandidateId(Long id, Long candidateId);
}
