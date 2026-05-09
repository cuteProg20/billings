package com.samwel.srlis.workflow.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceDTO {
    private Long serviceId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private Long processId;
    private String status;

    private Long feeStructureId;
    private String catalogueCode;
    private String catalogueName;
    private String processName;
    private int roleCount;
    private java.util.List<Long> roleIds;
    private java.util.List<String> rolesNames;

    private BigDecimal baseFee;

    private String serviceStructure;
}
