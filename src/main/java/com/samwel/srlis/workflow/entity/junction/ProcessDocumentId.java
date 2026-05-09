package com.samwel.srlis.workflow.entity.junction;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

// Separate Embeddable class for the Composite Key
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessDocumentId implements Serializable {
    @Column(name = "process_id")
    private Long processId;

    @Column(name = "document_id")
    private Long documentId;
}
