package com.samwel.srlis.workflow.service;

import com.samwel.srlis.workflow.dto.ApprovalStageDTO;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ApprovalStageService {
    ApprovalStageDTO getStageById(Long id);
    ApprovalStageDTO createStage(ApprovalStageDTO stageDTO);
    ApprovalStageDTO updateStage(Long id, ApprovalStageDTO stageDTO);
    void deleteStage(Long id);
    List<ApprovalStageDTO> getApprovalStagesByProcessId(Long processId);
    Page<ApprovalStageDTO> getApprovalStages(String search, Pageable pageable);
    List<ApprovalStageDTO> findAll();
    List<ApprovalStage> findByProcessProcessId(Long processId);
    List<ApprovalStageDTO> getBillableStagesByProcessId(Long processId);

}