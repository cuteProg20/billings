package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "process")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true, exclude = {"approvalStages", "services", "processDocuments"})
public class Process extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "process_id")
    private Long processId;

    private String name;
    private String displayName;

    // 1:M Relationship (FK is on ApprovalStage)
    @OneToMany(mappedBy = "process", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Builder.Default
    private Set<ApprovalStage> approvalStages = new HashSet<>();

    // 1:M to SERVICE
    @OneToMany(mappedBy = "process", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Builder.Default
    private Set<Service> services = new HashSet<>();

    @OneToMany(mappedBy = "process")
    @Builder.Default
    private Set<ProcessDocument> processDocuments = new HashSet<>();

    public List<ApprovalStage> getOrderedStages() {
        return approvalStages.stream()
                .sorted(Comparator.comparing(ApprovalStage::getSequence))
                .toList();
    }

    public ApprovalStage getFirstStage() {
        return getOrderedStages().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No stages defined for process: " + name));
    }

    public ApprovalStage getStageBySequence(Integer sequence) {
        return approvalStages.stream()
                .filter(s -> s.getSequence().equals(sequence))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Stage not found for sequence: " + sequence));
    }

}
