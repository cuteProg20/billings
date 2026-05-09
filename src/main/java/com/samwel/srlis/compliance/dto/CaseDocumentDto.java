package com.samwel.srlis.compliance.dto;

import com.samwel.srlis.compliance.entity.workflow.CaseDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Unified DTO for CaseDocument — upload form binding and view rendering.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseDocumentDto {

    // ── Response-only ─────────────────────────────────────────────────────────
    private Long          caseDocumentId;
    private String        uploadedByName;
    private LocalDateTime uploadedAt;
    private LocalDateTime createdAt;

    // ── Request + Response ────────────────────────────────────────────────────
    @NotBlank(message = "Filename is required")
    private String filename;

    @NotNull(message = "File type is required")
    private CaseDocument.DocumentFileType fileType;

    @NotBlank(message = "Storage URL is required")
    private String storageUrl;

    private String checksum;
}
