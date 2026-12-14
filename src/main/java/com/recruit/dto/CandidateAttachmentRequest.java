package com.recruit.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.recruit.model.CandidateAttachment;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class CandidateAttachmentRequest {
    private String attachmentType = "Resume";
    private String fileName;
    private String fileUrl;
    @Setter(AccessLevel.NONE)
    private Integer fileSizeKb;
    private String mimeType;

    @JsonSetter("fileSizeKb")
    public void setFileSizeKb(JsonNode value) {
        if (value == null || value.isNull()) {
            fileSizeKb = null;
        } else if (value.isIntegralNumber() && value.canConvertToInt()) {
            fileSizeKb = value.intValue();
        } else {
            throw new IllegalArgumentException("fileSizeKb must be an integer");
        }
    }

    @JsonAnySetter
    public void rejectUnknownField(String field, Object value) {
        throw new IllegalArgumentException("Unknown or read-only attachment field: " + field);
    }

    public void applyTo(CandidateAttachment attachment) {
        attachment.setAttachmentType(attachmentType);
        attachment.setFileName(fileName == null ? null : fileName.strip());
        attachment.setFileUrl(fileUrl == null ? null : fileUrl.strip());
        attachment.setFileSizeKb(fileSizeKb);
        attachment.setMimeType(mimeType == null ? null : mimeType.strip());
    }

    public static CandidateAttachmentRequest from(CandidateAttachment attachment) {
        CandidateAttachmentRequest request = new CandidateAttachmentRequest();
        request.attachmentType = attachment.getAttachmentType();
        request.fileName = attachment.getFileName();
        request.fileUrl = attachment.getFileUrl();
        request.fileSizeKb = attachment.getFileSizeKb();
        request.mimeType = attachment.getMimeType();
        return request;
    }
}
