package com.samwel.srlis.finance.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FineDTO {
    private Long fineId;
    private Double amount;
    private LocalDateTime dateIssued;
    private String reason;
    private String status;
    private LocalDateTime createdAt;
    private Long userId;
    private String issuedTo;
}