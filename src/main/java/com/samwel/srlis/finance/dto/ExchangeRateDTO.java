package com.samwel.srlis.finance.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeRateDTO {
    private Long rateId;
    private BigDecimal rate;
    private LocalDateTime createdAt;
}
