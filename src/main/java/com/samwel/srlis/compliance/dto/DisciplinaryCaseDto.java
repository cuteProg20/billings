package com.samwel.srlis.compliance.dto;



import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Unified DTO for DisciplinaryCase — form binding and view rendering.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisciplinaryCaseDto {

    // ── Response-only ─────────────────────────────────────────────────────────
    private Long          disciplinaryCaseId;
    private String        caseNumber;
    private DisciplinaryCase.CaseStatus status;
    private String        surveyorFullName;
    private String        surveyorLicenseNumber;
    private String        createdByName;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;

    @Builder.Default
    private List<CaseDocumentDto> attachments = new ArrayList<>();
    private CaseOutcomeDto outcome;

    // ── Request + Response ────────────────────────────────────────────────────
    @NotNull(message = "Surveyor is required")
    private Long surveyorId;

    @NotBlank(message = "Description is required")
    private String description;

    private String actionsTaken;

    // ── Status transition (inline action field) ────────────────────────────────
    private DisciplinaryCase.CaseStatus targetStatus;
    private String     transitionNote;
}
