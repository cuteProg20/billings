package com.samwel.srlis.workflow.dto.junction;

import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessDocumentDTO {
    private Long processId;
    private Long documentId;
    @Builder.Default
    private Set<Long> existingDocumentIds = new HashSet<>();
    private List<Long> documentIds;
    private LocalDateTime createdAt;

}
