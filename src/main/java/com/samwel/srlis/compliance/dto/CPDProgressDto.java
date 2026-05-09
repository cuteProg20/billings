package com.samwel.srlis.compliance.dto;

import lombok.*;

/**
 * Unified DTO for CPD dashboard progress ring (CM-01).
 * Pure response — no form binding needed.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CPDProgressDto {

    private Long   surveyorId;
    private String surveyorFullName;
    private int year;
    private int hoursRequired;
    private int hoursCompleted;
    private int hoursPending;
    private double completionPercentage;
    private boolean isCompliant;
    private int    daysUntilDeadline;
}
