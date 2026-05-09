package com.samwel.srlis.compliance.entity.workflow;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.compliance.entity.AuditableEntityListener;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "disciplinary_case")
@EntityListeners(AuditableEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(of = "disciplinaryCaseId", callSuper = false)
@ToString(callSuper = true)
public class DisciplinaryCase extends AuditableEntity {

    public enum CaseStatus {
        OPEN, INVESTIGATION, CLOSED_ACTIONED, CLOSED_NO_ACTION, APPEAL, SUSPENDED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long disciplinaryCaseId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "surveyor_profile_id", nullable = false)
    private Surveyor surveyor;

    @Column(name = "case_number", nullable = false, unique = true, length = 50)
    private String caseNumber;

    /** Domain timestamp — when the case was formally opened. */
    @Column(name = "opened_at", nullable = false)
    private LocalDateTime openedAt;

    /** Domain timestamp — when the case was closed (null while active). */
    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private CaseStatus status;

    @Lob
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Lob
    @Column(name = "actions_taken", columnDefinition = "TEXT")
    private String actionsTaken;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "disciplinaryCase", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CaseDocument> attachments = new ArrayList<>();
}
