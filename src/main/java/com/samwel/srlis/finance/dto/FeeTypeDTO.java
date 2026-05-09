package com.samwel.srlis.finance.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class FeeTypeDTO {
    private Long feeTypeId;
    private String gfsCode;
    private String name;
    private LocalDateTime createdAt;

    // Derived fields from the 1:M relationships
    private int feeStructureCount;
    private int projectFeeCount;

    public FeeTypeDTO(String gfsCode, String name) {
        this.gfsCode = gfsCode;
        this.name = name;
    }
}