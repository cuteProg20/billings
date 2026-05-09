package com.samwel.srlis.compliance.controller;


import com.samwel.srlis.actor.security.CustomUserDetails;
import com.samwel.srlis.compliance.dto.CPDProgressDto;
import com.samwel.srlis.compliance.dto.CPDRecordDto;
import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import com.samwel.srlis.compliance.service.CPDService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.Year;

/**
 * Thymeleaf controller for CPD Tracking (CM-01) and Submission Portal (CM-02).
 *
 * View mappings:
 *   cpd/dashboard    → surveyor progress ring + compliance table
 *   cpd/list         → all activities for a surveyor (paginated)
 *   cpd/form         → submit new CPD activity
 *   cpd/pending      → staff review queue (PENDING submissions)
 *   cpd/detail       → single activity detail
 */
@Controller
@RequestMapping("/cpd")
@RequiredArgsConstructor
@Slf4j
public class CPDController {

    private final CPDService cpdService;

    // ── CM-01: Dashboard ──────────────────────────────────────────────────────
    /**
     * GET /cpd/dashboard/{surveyorId}?year=2025
     * Shows progress ring, annual summary card, and compliance status table.
     * TC-CM01-02: ring fills proportionally to hours_done / hours_required.
     */
    @GetMapping({"/dashboard", "/dashboard/{surveyorId}"})
    //@PreAuthorize("hasAnyRole('SURVEYOR','STAFF','ADMIN')")
    public String dashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable(name = "surveyorId", required = false) Long pathId,
            @RequestParam(defaultValue = "0") int year,
            Model model) {
        // 1. Logic to determine which ID to use:
        // If an ID is in the URL, use it (Admins/Staff viewing others).
        // If the URL is just /dashboard, use the logged-in user's ID.
        Long activeSurveyorId = (pathId != null) ? pathId : userDetails.getUser().getSurveyor().getSurveyorId();

        // 2. Handle the "Year" logic
        int activeYear = (year == 0) ? Year.now().getValue() : year;

        // 3. Fetch data using the resolved activeSurveyorId
        CPDProgressDto progress = cpdService.getProgress(activeSurveyorId, activeYear);
        Page<CPDRecordDto> recentActivities = cpdService.listBySurveyor(activeSurveyorId,
                org.springframework.data.domain.PageRequest.of(0, 5,
                        org.springframework.data.domain.Sort.by("activityDate").descending()));
        // 4. Add to model
        model.addAttribute("progress",          progress);
        model.addAttribute("recentActivities",  recentActivities);
        model.addAttribute("surveyorId",        activeSurveyorId); // The ID being viewed
        model.addAttribute("year",              activeYear);
        model.addAttribute("currentYear",       Year.now().getValue());
        model.addAttribute("newActivity",       new CPDRecordDto());


        return "cpd/dashboard";
    }
    // ── CM-02: Submission history ─────────────────────────────────────────────

    /**
     * GET /cpd/activities/{surveyorId}?page=0&size=20
     * Paginated activity list with PENDING / APPROVED / REJECTED badges.
     * TC-CM02-03: status badge visible per row.
     */
    @GetMapping("/activities/{surveyorId}")
    //@PreAuthorize("hasAnyRole('SURVEYOR','STAFF','ADMIN')")
    public String listActivities(@RequestParam(value = "surveyorId", defaultValue = "2") Long surveyorId,
                                 @PageableDefault(size = 20, sort = "activityDate") Pageable pageable,
                                 Model model) {
        Page<CPDRecordDto> page = cpdService.listBySurveyor(surveyorId, pageable);
        model.addAttribute("activities",   page);
        model.addAttribute("surveyorId",   surveyorId);
        model.addAttribute("statuses",     CPDRecord.ApprovalStatus.values());
        model.addAttribute("menuGroup", "REPORTS");
        return "cpd/list";
    }

    // ── CM-02: New activity form ──────────────────────────────────────────────

    /**
     * GET /cpd/activities/new
     * Renders the submission form pre-populated with the surveyor's ID.
     */
    @GetMapping("/activities/new")
    //@PreAuthorize("hasAnyRole('SURVEYOR','STAFF','ADMIN')")
    public String newActivityForm(
            @RequestParam(value = "surveyorId", defaultValue = "2") Long surveyorId,
            Model model) {
        CPDRecordDto dto = new CPDRecordDto();
        dto.setSurveyorId(surveyorId);
        model.addAttribute("cpdRecord",  dto);
        model.addAttribute("surveyorId", surveyorId);
        model.addAttribute("menuGroup", "REPORTS");
        return "cpd/form";
    }

    /**
     * POST /cpd/activities
     * Submit a new CPD activity.
     * TC-CM02-01: evidenceUrl blank → validation error (stays on form).
     */
    @PostMapping("/activities")
    //@PreAuthorize("hasAnyRole('SURVEYOR','STAFF','ADMIN')")
    public String submitActivity(@Valid @ModelAttribute("cpdRecord") CPDRecordDto dto,
                                 BindingResult binding,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("surveyorId", dto.getSurveyorId());
            return "cpd/form";
        }
        try {
            cpdService.submit(dto, principal.getUser().getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "CPD activity submitted successfully.");
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("surveyorId",   dto.getSurveyorId());
            return "cpd/form";
        }
        return "redirect:/cpd/activities/" + dto.getSurveyorId();
    }

    // ── CM-02: Single record detail ───────────────────────────────────────────

    /**
     * GET /cpd/activities/{surveyorId}/{id}
     */
    @GetMapping("/activities/{surveyorId}/{id}")
    //@PreAuthorize("hasAnyRole('SURVEYOR','STAFF','ADMIN')")
    public String detail(@PathVariable Long surveyorId,
                         @PathVariable Long id,
                         Model model) {
        model.addAttribute("activity",   cpdService.findById(id));
        model.addAttribute("surveyorId", surveyorId);

        return "cpd/detail";
    }

    // ── CM-02: Pending review queue ───────────────────────────────────────────

    /**
     * GET /cpd/pending?page=0&size=20
     * Staff-only: all submissions awaiting approval/rejection.
     */
    @GetMapping("/pending")
    //@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public String pendingQueue(@PageableDefault(size = 20) Pageable pageable, Model model) {
        model.addAttribute("pendingPage", cpdService.listPending(pageable));
        return "cpd/pending";
    }

    /**
     * POST /cpd/activities/{id}/review
     * Staff approves or rejects a pending submission.
     * PRG pattern: redirect to pending queue on success.
     */
    @PostMapping("/activities/{id}/review")
    //@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public String reviewActivity(@PathVariable Long id,
                                 @RequestParam CPDRecord.ApprovalStatus decision,
                                 @RequestParam(required = false) String rejectionReason,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirectAttributes) {
        cpdService.review(id, decision, principal.getUser().getUserId());
        redirectAttributes.addFlashAttribute("successMessage",
                "Activity %s.".formatted(decision.name().toLowerCase()));
        return "redirect:/cpd/pending";
    }

    // ── CM-03: Manual compliance check trigger ────────────────────────────────

    /**
     * POST /cpd/compliance-check?year=2025  (ADMIN only)
     * Redirects back to dashboard with a flash message showing count.
     */
    @PostMapping("/compliance-check")
    //@PreAuthorize("hasRole('ADMIN')")
    public String runComplianceCheck(@RequestParam(defaultValue = "0") int year,
                                     @RequestParam Long surveyorId,
                                     RedirectAttributes redirectAttributes) {
        int activeYear = year == 0 ? Year.now().getValue() : year;
        int count = cpdService.runComplianceCheck(activeYear).size();
        redirectAttributes.addFlashAttribute("infoMessage",
                "Compliance check complete: %d non-compliant surveyor(s) for %d.".formatted(count, activeYear));
        return "redirect:/cpd/dashboard/" + surveyorId;
    }
}
