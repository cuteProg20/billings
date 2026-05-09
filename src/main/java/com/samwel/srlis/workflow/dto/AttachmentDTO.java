package com.samwel.srlis.workflow.dto;

import com.samwel.srlis.workflow.entity.Attachment.AttachmentType;
import com.samwel.srlis.workflow.entity.Attachment.VerificationCheck;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentDTO {

    private Long              attachmentId;
    private String            fileName;
    private String            fileType;
    private String            filePath;
    private Long              fileSize;
    private String            fieldName;
    private VerificationCheck verificationCheck;
    private AttachmentType    type;
    private LocalDateTime     createdAt;

    // Owners (at most one will be set)
    private Long applicationId;
    private Long invoiceId;
    private Long panelAssessmentId;

    // Computed
    public String getFileSizeFormatted() {
        if (fileSize == null) return "–";
        if (fileSize < 1024)    return fileSize + " B";
        if (fileSize < 1048576) return String.format("%.1f KB", fileSize / 1024.0);
        return                         String.format("%.1f MB", fileSize / 1048576.0);
    }
}