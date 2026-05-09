package com.samwel.srlis.finance.dto;


import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectFeeDTO {
    private Long projectFeeId;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Double rate;
    private String status;
    private String feeTypeId;
    private LocalDateTime createdAt;
}
