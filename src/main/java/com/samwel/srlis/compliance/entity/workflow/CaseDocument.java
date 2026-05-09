package com.samwel.srlis.compliance.entity.workflow;

import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.compliance.entity.AuditableEntityListener;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDateTime;


@Entity
@Table(name = "case_document")
@EntityListeners(AuditableEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(of = "caseDocumentId", callSuper = false)
@ToString(callSuper = true)
public class CaseDocument extends AuditableEntity {

    public enum DocumentFileType {
        PDF, JPEG, DOCX, OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caseDocumentId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "disciplinary_case_id", nullable = false)
    private DisciplinaryCase disciplinaryCase;

    @Column(nullable = false, length = 255)
    private String filename;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_type", length = 10)
    private DocumentFileType fileType;

    @Column(name = "storage_url", nullable = false, length = 1024)
    private String storageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    /** Domain timestamp — when the file was physically uploaded. */
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "checksum", length = 64)
    private String checksum;
}
