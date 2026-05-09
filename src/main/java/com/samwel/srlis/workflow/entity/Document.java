package com.samwel.srlis.workflow.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.Set;

@Entity
@Table(name = "document")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Document extends AuditableEntity {

    public enum DocumentFormat {
        PDF,
        DOCUMENT,
        PNG,
    }

    public enum DocumentType {
        APPLICATION_FORM,       // The main form a user submits (e.g., initial application)
        SUPPORTING_CREDENTIAL,  // Certificates, IDs, diplomas
        LEGAL_AGREEMENT,        // Contracts, memorandums
        INTERNAL_RECORD         // Internal system generation or logs
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Long documentId;

    // ALL ATTRIBUTES
    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private DocumentFormat format;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 50)
    private DocumentType documentType;

    // M:M Relationship (via PROCESS_DOCUMENT)
    @OneToMany(mappedBy = "document", fetch = FetchType.LAZY)
    private Set<ProcessDocument> processDocuments;
}
