package com.samwel.srlis.workflow.service.impl;


import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.workflow.mapper.ApprovalStageMapper;
import com.samwel.srlis.workflow.mapper.junction.ApplicationApprovalMapper;
import com.samwel.srlis.workflow.repository.ApplicationApprovalRepository;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import com.samwel.srlis.workflow.repository.ApprovalStageRepository;
import com.samwel.srlis.workflow.service.ApplicationApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationApprovalServiceImpl implements ApplicationApprovalService {


    private final ApplicationApprovalRepository approvalRepository;
    private final ApplicationApprovalMapper approvalMapper;
    private final ApplicationRepository applicationRepository;
    private final ApprovalStageMapper approvalStageMapper;
    private final ApprovalStageRepository approvalStageRepository;


        @Override
        public List<ApplicationApprovalDTO> getApprovalHistory(Long applicationId) {
            List<ApplicationApproval> approvals = approvalRepository
                    .findByApplicationApplicationIdOrderByActedAtAsc(applicationId);

            return approvalMapper.toDtoList(approvals);
        }

        @Override
        public ApplicationApprovalDTO getCurrentApproval(Long applicationId) {
            ApplicationApproval current = approvalRepository
                    .findByApplicationApplicationIdAndIsCurrentTrue(applicationId)
                    .orElseThrow(() -> new IllegalStateException("No current approval stage for application: " + applicationId));

            return approvalMapper.toDto(current);
        }

        @Override
        public List<ApplicationApprovalDTO> getCurrentTasksForUser(Long userId) {
            List<ApplicationApproval> tasks = approvalRepository.findCurrentTasksForUser(userId);
            return approvalMapper.toDtoList(tasks);
        }

        @Override
        public ApplicationApprovalDTO getById(Long approvalId) {
            ApplicationApproval approval = approvalRepository.findById(approvalId)
                    .orElseThrow(() -> new IllegalArgumentException("ApplicationApproval not found: " + approvalId));
            return approvalMapper.toDto(approval);
        }

        public Optional<ApplicationApprovalDTO> getCurrentApprovalByApplicationId(Long applicationId) {
            if (applicationId == null) {
                return Optional.empty();
            }

            return Optional.ofNullable(approvalMapper.toDto(approvalRepository.findByApplicationApplicationIdAndIsCurrentTrue(applicationId).orElseThrow(null)));
        }
}
