package com.samwel.srlis.compliance.controller;

import com.samwel.srlis.compliance.dto.ComplianceSummaryDto;
import com.samwel.srlis.compliance.service.ComplianceReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.Year;

/**
 * Thymeleaf controller for the Board Compliance Summary Report (CM-06).
 *
 * View mappings:
 *   reports/compliance  → quarterly gauge + CPD breakdown + case status bars
 *
 * Also exposes a @ResponseBody PDF download.
 */
@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
@Slf4j
public class ComplianceReportController {

    private final ComplianceReportService reportService;

    // ── CM-06: Compliance report page ─────────────────────────────────────────

    /**
     * GET /reports/compliance?quarter=2&year=2025
     * Renders the board compliance report view.
     * TC-CM06-01: cpdComplianceRate = compliant_count / total_surveyors * 100.
     *
     * Default: current quarter + current year if params are absent.
     */
    @GetMapping("/compliance")
    public String complianceReport(@RequestParam(defaultValue = "0") int quarter,
                                   @RequestParam(defaultValue = "0") int year,
                                   Model model) {
        int activeYear    = year    == 0 ? Year.now().getValue() : year;
        int activeQuarter = quarter == 0 ? currentQuarter()      : quarter;

        ComplianceSummaryDto summary = reportService.getQuarterlyReport(activeQuarter, activeYear);

        model.addAttribute("summary",        summary);
        model.addAttribute("activeQuarter",  activeQuarter);
        model.addAttribute("activeYear",     activeYear);
        model.addAttribute("currentYear",    Year.now().getValue());
        model.addAttribute("years",          java.util.List.of(activeYear - 1, activeYear));
        model.addAttribute("quarters",       java.util.List.of(1, 2, 3, 4));
        model.addAttribute("menuGroup", "REPORTS");
        return "reports/compliance";
    }

    // ── CM-06: PDF export ─────────────────────────────────────────────────────

    /**
     * GET /reports/compliance/export?quarter=2&year=2025
     * TC-CM06-02: PDF includes CPD and case sections with correct data.
     * Does not render a view — streams bytes directly to browser.
     */
    @GetMapping("/compliance/export")
    @ResponseBody
    public ResponseEntity<byte[]> exportPdf(@RequestParam int quarter,
                                            @RequestParam int year) {
        byte[] pdf      = reportService.exportPdf(quarter, year);
        String filename = "compliance-report-Q%d-%d.pdf".formatted(quarter, year);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static int currentQuarter() {
        return (java.time.LocalDate.now().getMonthValue() - 1) / 3 + 1;
    }
}
