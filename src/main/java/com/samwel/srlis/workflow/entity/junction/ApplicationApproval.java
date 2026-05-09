// Junction entity: Approval history per stage
package com.samwel.srlis.workflow.entity.junction;

import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Table(name = "application_approval")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
public class ApplicationApproval extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // In ApplicationApproval.java
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalAction action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approval_stage_id", nullable = false)
    private ApprovalStage approvalStage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_user_id")
    private User approver; // The internal user who acted

    private String comments;

    private String createdBy;

    private LocalDateTime actedAt;
    private String actedBy;

    private Boolean isCurrent; // True for the current active stage

    public enum ApprovalAction {
        SUBMITTED("Submitted"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        PROOF_OF_PAYMENT("Proof of Payment"),
        PENDING("Pending"),
        ROLLED_BACK("Rolled back");

        private final String displayName;
        ApprovalAction(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
}