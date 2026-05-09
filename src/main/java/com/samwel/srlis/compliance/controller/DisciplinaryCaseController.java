package com.samwel.srlis.compliance.controller;

import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.security.CustomUserDetails;
import com.samwel.srlis.actor.security.CustomUserDetailsService;
import com.samwel.srlis.actor.service.SurveyorService;
import com.samwel.srlis.compliance.dto.CaseDocumentDto;
import com.samwel.srlis.compliance.dto.CaseOutcomeDto;
import com.samwel.srlis.compliance.dto.DisciplinaryCaseDto;
import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import com.samwel.srlis.compliance.service.DisciplinaryCaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Thymeleaf controller for Disciplinary Case Management (CM-04) and
 * Case Outcome & Penalty Tracking (CM-08).
 *
 * View mappings:
 *   cases/board       → Kanban board (5 status columns, badge counts)
 *   cases/list        → flat paginated list with status filter
 *   cases/form        → open new case form
 *   cases/detail      → full case detail (attachments, outcome, timeline)
 *   cases/outcome     → outcome form for in-progress cases
 */
@Controller
@RequestMapping("/compliance/cases")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
@Slf4j
public class DisciplinaryCaseController {

    private final DisciplinaryCaseService caseService;
    private final SurveyorService surveyorService;

    // ── CM-04: Kanban board ───────────────────────────────────────────────────

    /**
     * GET /cases
     * Kanban board — 5 columns, each with a badge count.
     * TC-CM04-03: badge count on each column matches cases inside.
     */
    @GetMapping
    public String board(Model model) {
        model.addAttribute("openCases",        caseService.list(DisciplinaryCase.CaseStatus.OPEN,            unpaged()));
        model.addAttribute("investigationCases",caseService.list(DisciplinaryCase.CaseStatus.INVESTIGATION,  unpaged()));
        model.addAttribute("suspendedCases",   caseService.list(DisciplinaryCase.CaseStatus.SUSPENDED,       unpaged()));
        model.addAttribute("appealCases",      caseService.list(DisciplinaryCase.CaseStatus.APPEAL,          unpaged()));
        model.addAttribute("closedCases",      caseService.list(DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, unpaged()));
        model.addAttribute("statusCounts",     caseService.statusCounts());
        model.addAttribute("statuses",         DisciplinaryCase.CaseStatus.values());
        model.addAttribute("newCase",          new DisciplinaryCaseDto());
        return "cases/board";
    }

    // ── CM-04: List view ──────────────────────────────────────────────────────

    /**
     * GET /cases/list?status=OPEN&page=0&size=20
     */
    @GetMapping("/list")
    public String list(@RequestParam(required = false) DisciplinaryCase.CaseStatus status,
                       @PageableDefault(size = 20, sort = "openedAt") Pageable pageable,
                       Model model) {
        Page<DisciplinaryCaseDto> page = caseService.list(status, pageable);
        model.addAttribute("casePage",      page);
        model.addAttribute("activeStatus",  status);
        model.addAttribute("statuses",      DisciplinaryCase.CaseStatus.values());
        return "cases/list";
    }

    // ── CM-04: New case form ──────────────────────────────────────────────────

    /**
     * GET /cases/new
     */
    @GetMapping("/new")
    public String newCaseForm(
            @AuthenticationPrincipal Long currentUserId,
            Model model) {
        model.addAttribute("allSurveyors", surveyorService.getAllSurveyors());
        model.addAttribute("disciplinaryCase", new DisciplinaryCaseDto());
        model.addAttribute("statuses",         DisciplinaryCase.CaseStatus.values());
        return "cases/form";
    }

    /**
     * POST /cases
     * Opens a new disciplinary case.
     */
    @PostMapping
    public String openCase(@Valid @ModelAttribute("disciplinaryCase") DisciplinaryCaseDto dto,
                           BindingResult binding,
                           @AuthenticationPrincipal Long currentUserId,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes,
                           Model model) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        if (binding.hasErrors()) {
            model.addAttribute("statuses", DisciplinaryCase.CaseStatus.values());
            return "cases/form";
        }
        DisciplinaryCaseDto created = caseService.openCase(dto, userDetails.getUserId());
        redirectAttributes.addFlashAttribute("successMessage",
                "Case %s opened.".formatted(created.getCaseNumber()));
        return "redirect:/compliance/cases/" + created.getDisciplinaryCaseId();
    }

    // ── CM-04: Case detail ────────────────────────────────────────────────────

    /**
     * GET /cases/{id}
     * Full case detail: description, documents, outcome, action timeline.
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        DisciplinaryCaseDto caseDto = caseService.findById(id);
        model.addAttribute("case",            caseDto);
        model.addAttribute("allowedStatuses", allowedNext(caseDto.getStatus()));
        model.addAttribute("documentForm",    new CaseDocumentDto());
        model.addAttribute("outcomeForm",     caseDto.getOutcome() != null
                                                ? caseDto.getOutcome()
                                                : new CaseOutcomeDto());
        model.addAttribute("statuses",        DisciplinaryCase.CaseStatus.values());
        return "cases/detail";
    }

    // ── CM-04: Status transition ──────────────────────────────────────────────

    /**
     * POST /cases/{id}/status
     * TC-CM04-01: invalid transitions rejected.
     * TC-CM04-02: only ADMIN/SENIOR_STAFF can close.
     */
    @PostMapping("/{id}/status")
    public String transition(@PathVariable Long id,
                             @RequestParam DisciplinaryCase.CaseStatus targetStatus,
                             @RequestParam(required = false) String note,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirectAttributes) {
        try {
            DisciplinaryCaseDto updated = caseService.transition(id, targetStatus, note, principal.getUser().getUserId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Case %s moved to %s.".formatted(updated.getCaseNumber(), targetStatus));
        } catch (IllegalStateException | org.springframework.security.access.AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/compliance/cases/" + id;
    }

    // ── CM-04: Attach document ────────────────────────────────────────────────

    /**
     * POST /cases/{id}/documents
     */
    @PostMapping("/{id}/documents")
    public String attachDocument(@PathVariable Long id,
                                 @Valid @ModelAttribute("documentForm") CaseDocumentDto dto,
                                 BindingResult binding,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (binding.hasErrors()) {
            // Re-render detail page with validation errors
            DisciplinaryCaseDto caseDto = caseService.findById(id);
            model.addAttribute("case",            caseDto);
            model.addAttribute("allowedStatuses", allowedNext(caseDto.getStatus()));
            model.addAttribute("documentForm",    dto);
            model.addAttribute("outcomeForm",     caseDto.getOutcome() != null
                                                    ? caseDto.getOutcome() : new CaseOutcomeDto());
            return "cases/detail";
        }
        caseService.attachDocument(id, dto, principal.getUser().getUserId());
        redirectAttributes.addFlashAttribute("successMessage", "Document attached.");
        return "redirect:/compliance/cases/" + id;
    }

    // ── CM-08: Outcome form ───────────────────────────────────────────────────

    /**
     * GET /cases/{id}/outcome
     * Dedicated outcome-recording page (separate view for cleaner layout).
     */
    @GetMapping("/{id}/outcome")
    public String outcomeForm(@PathVariable Long id, Model model) {
        DisciplinaryCaseDto caseDto = caseService.findById(id);
        CaseOutcomeDto existing = null;
        try { existing = caseService.getOutcome(id); } catch (Exception ignored) {}
        model.addAttribute("case",        caseDto);
        model.addAttribute("outcomeForm", existing != null ? existing : new CaseOutcomeDto());
        model.addAttribute("readonly",    existing != null &&
                (caseDto.getStatus() == DisciplinaryCase.CaseStatus.CLOSED_ACTIONED ||
                 caseDto.getStatus() == DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION));
        model.addAttribute("menuGroup", "REPORTS");
        return "cases/outcome";
    }

    /**
     * POST /cases/{id}/outcome
     * TC-CM08-01: suspension penalty auto-triggers license suspension.
     * TC-CM08-02: outcome on closed case → error flash, redirect back.
     * TC-CM08-03: appealWindowEnd auto-calculated if left blank.
     */
    @PostMapping("/{id}/outcome")
    public String recordOutcome(@PathVariable Long id,
                                @Valid @ModelAttribute("outcomeForm") CaseOutcomeDto dto,
                                BindingResult binding,
                                @AuthenticationPrincipal Long currentUserId,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("case", caseService.findById(id));
            model.addAttribute("readonly", false);
            return "cases/outcome";
        }
        try {
            caseService.recordOutcome(id, dto, currentUserId);
            redirectAttributes.addFlashAttribute("successMessage", "Outcome recorded.");
            if (dto.isTriggersSuspension()) {
                redirectAttributes.addFlashAttribute("warningMessage",
                        "License suspension has been triggered automatically.");
            }
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/compliance/cases/" + id;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private static final java.util.Map<DisciplinaryCase.CaseStatus, java.util.List<DisciplinaryCase.CaseStatus>> NEXT_MAP =
            java.util.Map.of(
                DisciplinaryCase.CaseStatus.OPEN,            java.util.List.of(DisciplinaryCase.CaseStatus.INVESTIGATION, DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION),
                DisciplinaryCase.CaseStatus.INVESTIGATION,   java.util.List.of(DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION, DisciplinaryCase.CaseStatus.SUSPENDED),
                DisciplinaryCase.CaseStatus.SUSPENDED,       java.util.List.of(DisciplinaryCase.CaseStatus.APPEAL, DisciplinaryCase.CaseStatus.CLOSED_ACTIONED),
                DisciplinaryCase.CaseStatus.APPEAL,          java.util.List.of(DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION),
                DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, java.util.List.of(),
                DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION,java.util.List.of()
            );

    private java.util.List<DisciplinaryCase.CaseStatus> allowedNext(DisciplinaryCase.CaseStatus current) {
        return NEXT_MAP.getOrDefault(current, java.util.List.of());
    }

    private Pageable unpaged() {
        return org.springframework.data.domain.PageRequest.of(0, 200);
    }
}
