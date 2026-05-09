package com.samwel.srlis.compliance.dto;

import com.samwel.srlis.compliance.entity.AuditLog.AuditAction;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Unified DTO for AuditLog — read-only (append-only entity has no request form).
 * Filter fields are also carried here for the filter-form binding on the audit trail page.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogDto {

    // ── Response fields ───────────────────────────────────────────────────────
    private Long          auditLogId;
    private AuditAction   action;
    private String        entityType;
    private String        entityId;
    private String        performedBy;
    private Long          performedById;
    private String        ipAddress;
    private String        payload;
    private LocalDateTime performedAt;

    // ── Filter fields (bound from the filter form on the audit trail view) ────
    private String        filterPerformedBy;
    private AuditAction   filterAction;
    private String        filterEntityType;
    private LocalDateTime filterFrom;
    private LocalDateTime filterTo;
}
