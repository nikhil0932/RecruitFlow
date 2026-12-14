package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateSkill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, Long> {
    List<CandidateSkill> findByCandidateIdOrderByIdAsc(Long candidateId);

    Optional<CandidateSkill> findByIdAndCandidateId(Long id, Long candidateId);

    boolean existsByCandidateIdAndSkillNameIgnoreCase(Long candidateId, String skillName);
}
