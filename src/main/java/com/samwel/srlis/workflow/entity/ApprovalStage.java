// package com.samwel.srlis.workflow.entity
package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Optional;

@Entity
@Table(name = "approval_stage")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class ApprovalStage extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approval_stage_id")
    @EqualsAndHashCode.Include
    private Long approvalStageId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "process_id", nullable = false)
    @ToString.Exclude
    private Process process;

    @Column(name = "stage_name", nullable = false, length = 100)
    private String stageName;

    @Column(name = "approval_flow", nullable = true, length = 50)
    private String approvalFLow;

    @Builder.Default
    private Boolean isBillable = false;

    @Column(name = "sequence", nullable = false)
    private Integer sequence;

    @Column(name = "rollback_sequence")
    private Integer rollbackSequence;

    @Column(name = "rollback_approval_level")
    private String rollbackApprovalLevel;

    // Navigation helpers
    public Optional<ApprovalStage> getNextStage() {
        if (approvalFLow == null || process == null) return Optional.empty();
        return process.getApprovalStages().stream()
                .filter(s -> approvalFLow.equalsIgnoreCase(s.getApprovalFLow()))
                .findFirst();
    }

    public Optional<ApprovalStage> getResubmitStage() {
        if (rollbackApprovalLevel == null || process == null) return Optional.empty();
        return process.getApprovalStages().stream()
                .filter(s -> rollbackApprovalLevel.equalsIgnoreCase(s.getApprovalFLow()))
                .findFirst();
    }
}