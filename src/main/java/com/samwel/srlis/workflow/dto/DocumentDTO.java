package com.samwel.srlis.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentDTO {
    private Long documentId;
    private String title;
    private String description;
    private String format;
    private String documentType;
    private LocalDateTime createdAt;
    //private int processCount;
}
