package com.samwel.srlis.metadata.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CatalogueDTO {
    private String code;
    private String name;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private int serviceCount; // Derived from the 1:M relationship
}
