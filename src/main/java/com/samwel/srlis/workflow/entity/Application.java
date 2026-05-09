package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.finance.entity.Payment;
import com.samwel.srlis.metadata.entity.Certificate;
import com.samwel.srlis.metadata.entity.License;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.workflow.entity.junction.ApplicationNotes;
import com.samwel.srlis.workflow.entity.junction.ApplicationPanelAssessment;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "application")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Application extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long applicationId;

    @Column(nullable = false, unique = true)
    private String applicationNumber;

    @Column(name = "current_stage_name")
    private String currentStageName;

    @Column(name = "current_approval_level")
    private String currentApprovalLevel;

    @Column(name = "current_sequence")
    private Integer currentSequence;

    private LocalDateTime submittedAt;
    private LocalDateTime completedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    private BigDecimal totalAmountTZS;

    private String applicationTypeId;

    private LocalDateTime dateSubmitted;

    @Builder.Default
    private Boolean billable = true;

    @Builder.Default
    private Long processId = 1L;

    // ── Transient view-model helpers (not persisted) ──────────────────────────

    @Transient
    private String supervisorName;

    @Transient
    private String supervisorPhone;

    @Transient
    private String scheme;

    @Transient
    private BigDecimal value;

    @Transient
    private String schemeNumber;

    @Transient
    private Long streetId;

    @Transient
    private String streetName;

    // ── Relationships ─────────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User creatorUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Service service;

    @OneToMany(mappedBy = "application", fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<ApplicationNotes> applicationNotes = new HashSet<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<ApplicationPanelAssessment> panelAssessments = new HashSet<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<ApplicationApproval> applicationApprovals = new HashSet<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Attachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Invoice> invoices = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "application", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<License> generatedLicense = new ArrayList<>();

    @OneToMany(mappedBy = "application", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Certificate> generatedCertificate = new ArrayList<>();

    @OneToMany(mappedBy = "application", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Project> projects = new ArrayList<>();

    // ── Enums ─────────────────────────────────────────────────────────────────

    public enum ApplicationStatus {
        SUBMITTED("Submitted"),
        IN_PROGRESS("In Progress"),
        PAID_IN_PROGRESS("Paid – In Progress"),
        RETURNED_FOR_REVISION("Returned for Revision"),
        APPROVED("Approved"),
        REJECTED("Rejected");

        private final String displayName;
        ApplicationStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public enum ApplicationType {
        NEW, RENEWAL, AMENDMENT, TRANSFER, CANCELLATION, REINSTATEMENT, DUPLICATE
    }

    public enum PaymentStatus {
        PENDING("Pending"),
        PARTIALLY_PAID("Partially Paid"),
        PAID("Paid"),
        WAIVED("Waived");

        private final String displayName;
        PaymentStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
}