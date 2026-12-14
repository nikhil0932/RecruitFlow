package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateRecognition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRecognitionRepository extends JpaRepository<CandidateRecognition, Long> {
    List<CandidateRecognition> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateRecognition> findByIdAndCandidateId(Long id, Long candidateId);
}
