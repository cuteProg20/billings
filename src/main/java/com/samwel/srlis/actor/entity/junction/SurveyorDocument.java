package com.samwel.srlis.actor.entity.junction;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.workflow.entity.Document;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.OffsetDateTime;

@Entity
@Table(name = "surveyor_document_link")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SurveyorDocument extends AuditableEntity {

    public enum SubmissionStatus {
        UPLOADED,
        PENDING_REVIEW,
        VALID,
        INVALID,
        EXPIRED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "surveyor_id", nullable = false)
    @ToString.Exclude
    private Surveyor surveyor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    @ToString.Exclude
    private Document document;


    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "storage_path", nullable = false)
    private String storagePath;

    // Status of the submission
    @Enumerated(EnumType.STRING)
    @Column(name = "submission_status", nullable = false)
    @Builder.Default
    private SubmissionStatus status = SubmissionStatus.UPLOADED;

    @Column(name = "submission_date")
    private OffsetDateTime submissionDate;
}