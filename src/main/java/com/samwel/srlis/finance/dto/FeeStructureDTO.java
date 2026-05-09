package com.samwel.srlis.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeStructureDTO {
    private Long feeStructureId;
    private BigDecimal amountTZS;
    private BigDecimal amountUSD;
    private String feeTypeGfccode;
    private String feeTypeName;
    private LocalDateTime createdAt;
    private Long offeringId;
    private String offeringName;
}