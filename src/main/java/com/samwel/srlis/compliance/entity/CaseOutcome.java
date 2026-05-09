package com.samwel.srlis.compliance.entity;

import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDate;

/**
 * CM-08: Records the outcome, penalty type and appeal window for a disciplinary case.
 * recordedAt is provided by AuditableEntity#createdAt (set automatically on persist).
 */
@Entity
@Table(name = "case_outcome")
@EntityListeners(AuditableEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(of = "caseOutcomeId", callSuper = false)
@ToString(callSuper = true)
public class CaseOutcome extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caseOutcomeId;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "disciplinary_case_id", nullable = false, unique = true)
    private DisciplinaryCase disciplinaryCase;

    @Column(name = "decision_type", nullable = false, length = 50)
    private String decisionType;

    @Lob
    @Column(name = "penalty_description", columnDefinition = "TEXT")
    private String penaltyDescription;

    @Column(name = "triggers_suspension", nullable = false)
    private boolean triggersSuspension;

    /** TC-CM08-03: auto-calculated as outcomeDate + 30 days if not provided. */
    @Column(name = "appeal_window_end")
    private LocalDate appealWindowEnd;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;
}
