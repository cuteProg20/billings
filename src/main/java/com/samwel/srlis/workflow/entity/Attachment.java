package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.workflow.entity.junction.ApplicationPanelAssessment;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "attachment")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"application", "invoice", "panelAssessment"})
@ToString(callSuper = true, exclude = {"application", "invoice", "panelAssessment"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Attachment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attachmentId;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_path", columnDefinition = "TEXT", nullable = false)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "field_name")
    private String fieldName;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_check")
    @Builder.Default
    private VerificationCheck verificationCheck = VerificationCheck.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private AttachmentType type;

    // ── Relationships ─────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id")
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "panel_assessment_id")
    private ApplicationPanelAssessment panelAssessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    // ── Helper Methods (CRITICAL) ─────────────────────────────────────────

    public void attachToApplication(Application application) {
        clearParents();
        this.application = application;
        application.getAttachments().add(this);
    }

    public void attachToInvoice(Invoice invoice) {
        clearParents();
        this.invoice = invoice;
        invoice.getPaymentProofs().add(this);
    }

    public void attachToPanel(ApplicationPanelAssessment panel) {
        clearParents();
        this.panelAssessment = panel;
        panel.getAttachments().add(this);
    }

    private void clearParents() {
        this.application = null;
        this.invoice = null;
        this.panelAssessment = null;
    }

    // ── Validation (VERY IMPORTANT) ───────────────────────────────────────

    @PrePersist
    @PreUpdate
    public void validateSingleParent() {
        int count = 0;
        if (application != null) count++;
        if (invoice != null) count++;
        if (panelAssessment != null) count++;

        if (count != 1) {
            throw new IllegalStateException(
                    "Attachment must belong to exactly ONE parent (application, invoice, or panelAssessment)"
            );
        }
    }

    // ── Enums ─────────────────────────────────────────────────────────────

    public enum AttachmentType {
        REQUIREMENT("Requirement"),
        PAYMENT("Payment");

        private final String name;
        AttachmentType(String name) { this.name = name; }
        public String getName() { return name; }
    }

    public enum VerificationCheck {
        PENDING("Pending"),
        APPROVED("Approved"),
        REJECTED("Rejected");

        private final String name;
        VerificationCheck(String name) { this.name = name; }
        public String getName() { return name; }
    }
}
