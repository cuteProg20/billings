package com.samwel.srlis.workflow.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalStageDTO {

    private Long approvalStageId;
    private String stageName;
    private String approvalFlow;
    private Boolean isBillable;
    private Long processId;
    private Integer sequence;
    private LocalDateTime createdAt;

    private Integer rollbackSequence;
    private String rollbackApprovalLevel;

}
