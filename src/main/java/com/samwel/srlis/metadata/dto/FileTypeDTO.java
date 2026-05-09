package com.samwel.srlis.metadata.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FileTypeDTO {
    private Long fileTypeId;
    private String name;
    // Audit fields can be included here if needed by the client
}
