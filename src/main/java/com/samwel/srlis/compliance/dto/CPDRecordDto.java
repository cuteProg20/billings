package com.samwel.srlis.compliance.dto;


import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Unified DTO for CPDRecord — used for form binding (request) and view rendering (response).
 * Validation annotations apply on form submission; response-only fields are nullable.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CPDRecordDto {

    // ── Response-only ─────────────────────────────────────────────────────────
    private Long   cpdRecordId;
    private String surveyorFullName;
    private String surveyorLicenseNumber;
    private String approvedByName;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
    private CPDRecord.ApprovalStatus approvalStatus;

    // ── Request + Response ────────────────────────────────────────────────────
    @NotNull(message = "Surveyor is required")
    private Long surveyorId;

    @NotBlank(message = "Activity title is required")
    @Size(max = 255, message = "Title must be 255 characters or fewer")
    private String activityTitle;

    @Size(max = 255)
    private String provider;

    @NotNull(message = "Points are required")
    @Min(value = 1, message = "Points must be at least 1")
    private Integer points;

    @NotNull(message = "Activity date is required")
    @PastOrPresent(message = "Activity date cannot be in the future")
    private LocalDate activityDate;

    @NotBlank(message = "Supporting document URL is required")
    @Size(max = 255)
    private String evidenceUrl;

    // ── Approval action (staff review only) ───────────────────────────────────
    private String rejectionReason;
}
