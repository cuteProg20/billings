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
public class ProcessDTO {
    private Long processId;
    private String name;
    private String displayName;
    private int serviceCount;
    private boolean hasApprovalStages;
    private int feeStructureCount;
    private LocalDateTime createdAt;
}
