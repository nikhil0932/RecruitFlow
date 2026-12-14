package com.recruit.repository;

import java.util.List;
import java.util.Optional;

import com.recruit.model.CandidateAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateAttachmentRepository extends JpaRepository<CandidateAttachment, Long> {
    List<CandidateAttachment> findByCandidateIdOrderByIdAsc(Long candidateId);
    Optional<CandidateAttachment> findByIdAndCandidateId(Long id, Long candidateId);
}
