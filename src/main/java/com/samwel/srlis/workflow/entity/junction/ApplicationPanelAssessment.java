package com.samwel.srlis.workflow.entity.junction;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "application_panel_assessment")
@Setter
@Getter
@EqualsAndHashCode(callSuper = true, exclude = {"application"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApplicationPanelAssessment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "panel_assessment_id")
    private Long panelAssessmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = true)
    private Application application;

    @Column(nullable = false)
    private LocalDateTime assessmentDate;

    @Column(length = 100, nullable = true)
    private String panelChairName;

    @ElementCollection
    @CollectionTable(name = "assessment_panel_members", joinColumns = @JoinColumn(name = "panel_assessment_id"))
    @Column(name = "member_name")
    @Builder.Default
    private Set<String> panelMembers = new HashSet<>();

    @Column(length = 500,  nullable = true)
    private String assessmentNotes;

    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AssessmentOutcome outcome = AssessmentOutcome.PENDING;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal score;

    @Column(precision = 5, scale = 2, nullable = true)
    private Boolean isInterview;

    @OneToMany(mappedBy = "panelAssessment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<Attachment> attachments = new ArrayList<>();

}

