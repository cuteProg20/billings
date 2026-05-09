package com.samwel.srlis.compliance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Unified DTO for CaseOutcome — outcome form binding and view rendering.
 * TC-CM08-03: appealWindowEnd auto-calculated as outcomeDate + 30 days if null.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseOutcomeDto {

    // ── Response-only ─────────────────────────────────────────────────────────
    private Long          caseOutcomeId;
    private Long          caseId;
    private String        recordedByName;
    private LocalDateTime recordedAt;
    private LocalDateTime createdAt;

    // ── Request + Response ────────────────────────────────────────────────────
    @NotBlank(message = "Decision type is required")
    private String decisionType;

    private String  penaltyDescription;
    private boolean triggersSuspension;
    private LocalDate appealWindowEnd;
}
