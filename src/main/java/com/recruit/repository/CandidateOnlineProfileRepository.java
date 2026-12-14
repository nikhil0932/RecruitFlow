package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateOnlineProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateOnlineProfileRepository extends JpaRepository<CandidateOnlineProfile, Long> {
    List<CandidateOnlineProfile> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateOnlineProfile> findByIdAndCandidateId(Long id, Long candidateId);
}
