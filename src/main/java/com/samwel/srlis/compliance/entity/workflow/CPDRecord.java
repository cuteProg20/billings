package com.samwel.srlis.compliance.entity.workflow;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.compliance.entity.AuditableEntityListener;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cpd_record")
@EntityListeners(AuditableEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(of = "cpdRecordId", callSuper = false)
@ToString(callSuper = true)
public class CPDRecord extends AuditableEntity {

    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cpdRecordId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "surveyor_profile_id", nullable = false)
    private Surveyor surveyor;

    @Column(name = "activity_title", nullable = false, length = 255)
    private String activityTitle;

    @Column(name = "provider", length = 255)
    private String provider;

    @Column(name = "points", nullable = false)
    private Integer points;

    @Column(name = "activity_date")
    private LocalDate activityDate;

    @Column(name = "evidence_url", length = 255)
    private String evidenceUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", length = 20)
    private ApprovalStatus approvalStatus;

    /** Domain timestamp — when staff approved or rejected. */
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
}
