package com.samwel.srlis.workflow.dto;

import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.finance.dto.InvoiceDTO;
import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;
import com.samwel.srlis.workflow.entity.Application.ApplicationStatus;
import com.samwel.srlis.workflow.entity.Application.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDTO {

    private Long   applicationId;
    private String applicationNumber;
    private String applicationTypeId;

    // Stage tracking
    private String  currentStageName;
    private String  currentApprovalLevel;
    private Integer currentSequence;
    private String  firstStage;
    private String  creatorFullName;
    private String  createdBy;

    // Timestamps
    private LocalDateTime submittedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime dateSubmitted;

    // Status
    @Builder.Default
    private PaymentStatus     paymentStatus = PaymentStatus.PENDING;

    @Builder.Default
    private ApplicationStatus status        = ApplicationStatus.SUBMITTED;

    // Financials
    private BigDecimal totalAmountTZS;
    private Boolean    billable;
    private Long       feeStructureId;
    private String     feeTypeName;

    // Creator
    @NotNull(message = "Creator user is required")
    private Long    creatorUserId;
    private String  creatorUserName;
    private UserDTO creatorUser;

    // Service & process
    @NotNull(message = "Service is required")
    private Long   serviceId;
    private String serviceName;
    private Long   processId;
    private String processName;

    // Surveyor link
    private String surveyorRegistrationNumber;

    // Location
    private Long   regionId;
    private String regionName;
    private Long   districtId;
    private String districtName;
    private Long   councilId;
    private String councilName;
    private Long   wardId;
    private String wardName;
    private Long   streetId;
    private String streetName;

    // Rejection
    private String rejectionReason;

    // ── Transient context fields (populated by service layer, never persisted) ─
    // Supervisor details (project-linked applications)
    private String     supervisorName;
    private String     supervisorPhone;

    // Scheme / planning context
    private String     scheme;
    private BigDecimal value;        // monetary value of the scheme
    private String     schemeNumber;

    // Children
    @Builder.Default
    private List<ApplicationApprovalDTO> applicationApprovals = new ArrayList<>();

    @Builder.Default
    private List<AttachmentDTO> attachments = new ArrayList<>();

    @Builder.Default
    private List<InvoiceDTO> invoices = new ArrayList<>();

    @Builder.Default
    private List<ProjectDTO> projects = new ArrayList<>();

    // ── Computed helpers ───────────────────────────────────────────────────────

    public boolean isPaid() {
        return paymentStatus == PaymentStatus.PAID
                || paymentStatus == PaymentStatus.WAIVED;
    }

    public boolean canProceedToReview() {
        return status == ApplicationStatus.SUBMITTED && isPaid();
    }

    public boolean isEditable() {
        return status == ApplicationStatus.SUBMITTED;
    }

    public boolean canBeApproved() {
        return status == ApplicationStatus.IN_PROGRESS
                || status == ApplicationStatus.PAID_IN_PROGRESS;
    }
}