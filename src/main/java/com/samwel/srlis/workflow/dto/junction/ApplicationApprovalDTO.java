package com.samwel.srlis.workflow.dto.junction;


import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationApprovalDTO {

    private Long id;

    private Long applicationId;
    private String applicationNumber;

    private Long approvalStageId;
    private String stageName;

    private Long approverUserId;
    private String approverFullName;

    private ApplicationApproval.ApprovalAction action;
    private String actionDisplayName;

    private String comments;

    private LocalDateTime actedAt;

    private String actedBy;

    private Boolean isCurrent;

    private String createdBy;
}
