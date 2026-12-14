package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateLanguage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateLanguageRepository extends JpaRepository<CandidateLanguage, Long> {
    List<CandidateLanguage> findByCandidateIdOrderByIdAsc(Long candidateId);

    Optional<CandidateLanguage> findByIdAndCandidateId(Long id, Long candidateId);

    boolean existsByCandidateIdAndLanguageNameIgnoreCase(Long candidateId, String languageName);
}
