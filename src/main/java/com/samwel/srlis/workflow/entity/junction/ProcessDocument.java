package com.samwel.srlis.workflow.entity.junction;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.Document; // Assuming Document is in the same module
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.io.Serializable;

@Entity
@Table(name = "process_document")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ProcessDocument extends AuditableEntity {

    // Composite Primary Key definition
    @EmbeddedId
    private ProcessDocumentId id;

    // Foreign Keys forming the composite key
    @MapsId("processId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "process_id", nullable = false)
    private Process process; // FK to PROCESS

    @MapsId("documentId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document; // FK to DOCUMENT
}