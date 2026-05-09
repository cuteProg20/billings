package com.samwel.srlis.compliance.controller;

import com.samwel.srlis.compliance.dto.AuditLogDto;
import com.samwel.srlis.compliance.entity.AuditLog.AuditAction;
import com.samwel.srlis.compliance.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

/**
 * Thymeleaf controller for the immutable Audit Trail viewer (CM-05).
 *
 * View mappings:
 *   audit/list  → filterable paginated audit log table
 *
 * Also exposes a @ResponseBody CSV download (does not render a view).
 */
@Controller
@RequestMapping("/compliance/audit")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AuditLogController {

    private final AuditLogService auditLogService;

    // ── CM-05: Audit trail viewer ─────────────────────────────────────────────

    /**
     * GET /audit
     * Renders the audit trail table with optional filters.
     * TC-CM05-03: date range filter returns correct entries.
     *
     * The same AuditLogDto carries both the filter form state and the page results,
     * so Thymeleaf binds the filter fields directly from the model attribute.
     */
    @GetMapping
    public String list(@RequestParam(required = false) String performedBy,
                       @RequestParam(required = false) AuditAction action,
                       @RequestParam(required = false) String entityType,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                       @PageableDefault(size = 50, sort = "createdAt") Pageable pageable,
                       Model model) {

        Page<AuditLogDto> page = auditLogService.query(
                performedBy, action, entityType, from, to, pageable);

        // Filter form state — pre-populates the form fields on re-render
        AuditLogDto filterState = AuditLogDto.builder()
                .filterPerformedBy(performedBy)
                .filterAction(action)
                .filterEntityType(entityType)
                .filterFrom(from)
                .filterTo(to)
                .build();

        model.addAttribute("auditPage",   page);
        model.addAttribute("filter",      filterState);
        model.addAttribute("actions",     AuditAction.values());
        model.addAttribute("menuGroup", "REPORTS");
        return "audit/list";
    }

    // ── CM-05: CSV export ─────────────────────────────────────────────────────

    /**
     * GET /audit/export
     * Downloads filtered results as CSV for Excel (no view — ResponseBody).
     * TC-CM05-03 export: same filter params as the list endpoint.
     */
    @GetMapping("/export")
    @ResponseBody
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        byte[] csv = auditLogService.exportCsv(performedBy, action, entityType, from, to);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit-log.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
