package com.samwel.srlis.compliance.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

/**
 * Unified DTO for the quarterly board compliance report (CM-06).
 * Pure response — no form binding.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceSummaryDto {

    private int quarter;
    private int year;

    // ── CPD section ───────────────────────────────────────────────────────────
    private long   totalSurveyors;
    private long   compliantSurveyors;
    private double cpdComplianceRate;
    private Map<String, Long> complianceByCategory;

    // ── Disciplinary section ──────────────────────────────────────────────────
    private long openCases;
    private long underInvestigation;
    private long closedActioned;
    private long closedNoAction;
    private long appealCases;
    private long suspendedCases;

    @Builder.Default
    private List<SurveyorRow> nonCompliantSurveyors = List.of();

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SurveyorRow {
        private String  surveyorName;
        private String  licenseNumber;
        private int     hoursCompleted;
        private int     hoursRequired;
        private boolean isCompliant;
    }
}
