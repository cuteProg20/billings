package com.samwel.srlis.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferingDTO {
    private Long offeringId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private Set<FeeStructureDTO> feeStructures;
}