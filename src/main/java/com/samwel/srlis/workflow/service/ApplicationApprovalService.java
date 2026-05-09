package com.samwel.srlis.workflow.service;


import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;

import java.util.List;

public interface ApplicationApprovalService {

    List<ApplicationApprovalDTO> getApprovalHistory(Long applicationId);

    ApplicationApprovalDTO getCurrentApproval(Long applicationId);

    List<ApplicationApprovalDTO> getCurrentTasksForUser(Long userId);

    ApplicationApprovalDTO getById(Long approvalId);
}
