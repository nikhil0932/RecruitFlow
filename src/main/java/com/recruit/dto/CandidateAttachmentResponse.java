package com.recruit.dto;

import java.time.Instant;

import com.recruit.model.CandidateAttachment;

public record CandidateAttachmentResponse(Long id, Long candidateId, String attachmentType,
        String fileName, String fileUrl, Integer fileSizeKb, String mimeType, Instant createdAt, Instant updatedAt) {
    public static CandidateAttachmentResponse from(CandidateAttachment attachment) {
        return new CandidateAttachmentResponse(attachment.getId(), attachment.getCandidate().getId(),
                attachment.getAttachmentType(), attachment.getFileName(), attachment.getFileUrl(),
                attachment.getFileSizeKb(), attachment.getMimeType(), attachment.getCreatedAt(), attachment.getUpdatedAt());
    }
}
