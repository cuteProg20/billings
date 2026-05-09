package com.samwel.srlis.compliance.entity;

import com.samwel.srlis.actor.entity.Resource;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Immutable;

/**
 * CM-05: Immutable, append-only audit trail.
 *
 * Design notes:
 * - {@code @Immutable} tells Hibernate to never issue UPDATE statements.
 * - AuditableEntity provides createdAt (= performedAt), updatedAt, deletedAt.
 *   updatedAt / deletedAt will always remain null — this is intentional.
 * - No @EntityListeners: we set createdAt manually in AuditLogServiceImpl
 *   so the timestamp is always explicit and not subject to clock drift between
 *   the listener and the actual write.
 *
 * TC-CM05-01: one entry per mutating API call (enforced by AuditAspect).
 * TC-CM05-02: DELETE blocked by DB trigger (V3 migration) and repository override.
 */
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_user",      columnList = "performed_by"),
        @Index(name = "idx_audit_entity",    columnList = "entity_type, entity_id"),
        @Index(name = "idx_audit_timestamp", columnList = "created_at"),
        @Index(name = "idx_audit_action",    columnList = "action")
})
@Immutable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(of = "auditLogId", callSuper = false)
@ToString(callSuper = true)
public class AuditLog extends AuditableEntity {

    public enum AuditAction {
        //
        // -------------------------------------------------------------------------
        // CRUD
        // -------------------------------------------------------------------------
        CREATE, UPDATE, DELETE,

        // -------------------------------------------------------------------------
        // Authentication & Session
        // -------------------------------------------------------------------------
        LOGIN,  LOGOUT, PASSWORD_CHANGE,

        // -------------------------------------------------------------------------
        // Workflow & Approval
        // -------------------------------------------------------------------------
        SUBMIT,  APPROVE,  REJECT,  RETURN,  ESCALATE, DELEGATE,  REVOKE,

        // -------------------------------------------------------------------------
        // Payment
        // -------------------------------------------------------------------------
        PAYMENT_SUCCESS,  PAYMENT_FAILURE,

        // -------------------------------------------------------------------------
        // Profile
        // -------------------------------------------------------------------------
        PROFILE_UPDATE,

        // CPD
        CPD_SUBMITTED, CPD_APPROVED, CPD_REJECTED,
        // Disciplinary
        CASE_OPENED, CASE_STATUS_CHANGED, CASE_CLOSED, OUTCOME_RECORDED, SUSPENSION_TRIGGERED,
        // Documents
        DOCUMENT_ATTACHED,
        // Auth / system
        USER_LOGIN, USER_LOGOUT, REPORT_EXPORTED
    }

    public enum EntityType {

        // -------------------------------------------------------------------------
        // Identity & Access Management
        // -------------------------------------------------------------------------
        FIRM,
        USER,
        ROLE,
        PERMISSION,
        USER_ROLE,
        ROLE_PERMISSION,
        PASSWORD_RESET_TOKEN,

        // -------------------------------------------------------------------------
        // System & Infrastructure
        // -------------------------------------------------------------------------
        APPLICATION,
        SERVICE,
        PROCESS,
        PROCESS_ACTION,
        RESOURCE,
        CONFIGURATION,
        NUMBER_SEQUENCE,
        FILE_TYPE,
        NOTIFICATION,

        // -------------------------------------------------------------------------
        // Organisational Structure
        // -------------------------------------------------------------------------
        COUNCIL,
        OFFICE,
        REGION,
        DISTRICT,
        WARD,
        STREET,

        // -------------------------------------------------------------------------
        // Financial
        // -------------------------------------------------------------------------
        CATALOGUE,
        EXCHANGE_RATE,
        FEE_STRUCTURE,
        FEE_TYPE,
        FINE,
        OFFERING,
        PROJECT_FEE,
        INVOICE,
        PAYMENT,

        // -------------------------------------------------------------------------
        // Licensing & Certification
        // -------------------------------------------------------------------------
        LICENCE,
        CERTIFICATE,
        SURVEYOR,
        APPROVAL_STAGE,
        INSTRUCTION,

        // -------------------------------------------------------------------------
        // Projects & Cases
        // -------------------------------------------------------------------------
        PROJECT,
        DISCIPLINARY_CASE,
        CPD_RECORD,

        // -------------------------------------------------------------------------
        // Documents & Attachments
        // -------------------------------------------------------------------------
        DOCUMENT,
        CASE_DOCUMENT,
        ATTACHMENT;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditLogId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 40)
    private AuditAction action;

    @Column(name = "entity_type", nullable = false, length = 60)
    private String entityType;

    @Column(name = "entity_id", nullable = false, length = 36)
    private String entityId;

    @Column(name = "performed_by", length = 100)
    private String performedBy;

    @Column(name = "performed_by_id")
    private Long performedById;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Lob
    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id")
    private Resource resource;

    // performedAt  → use AuditableEntity#createdAt (set explicitly before save)
    // updatedAt    → always null (immutable)
    // deletedAt    → always null (immutable)
}
