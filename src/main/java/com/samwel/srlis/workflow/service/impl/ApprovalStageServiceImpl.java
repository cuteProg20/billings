package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.core.exception.ServiceIllegalStateException;
import com.samwel.srlis.workflow.dto.ApprovalStageDTO;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.mapper.ApprovalStageMapper;
import com.samwel.srlis.workflow.repository.ApprovalStageRepository;
import com.samwel.srlis.workflow.repository.ProcessRepository;
import com.samwel.srlis.workflow.service.ApprovalStageService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalStageServiceImpl implements ApprovalStageService {

    private final ApprovalStageRepository approvalStageRepository;
    private final ProcessRepository processRepository;
    private final ApprovalStageMapper approvalStageMapper;
    private static final String RESOURCE_NAME = "ApprovalStage";

    private ApprovalStage findStageEntityById(Long id) {
        return approvalStageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ApprovalStage", "id", id));
    }

    // ====================================================================
    // 1. READ OPERATIONS
    // ====================================================================

    @Override
    @Transactional(readOnly = true)
    public ApprovalStageDTO getStageById(Long id) {
        return approvalStageMapper.toDto(findStageEntityById(id));
    }

    // ====================================================================
    // 2. CREATE OPERATION
    // ====================================================================

    @Override
    @Transactional
    public ApprovalStageDTO createStage(ApprovalStageDTO stageDTO) {
        Long processId = stageDTO.getProcessId(); // Assuming DTO carries processId

        if (processId == null) {
            throw new ServiceIllegalStateException("Approval Stage must be linked to a Process.");
        }

        // 1. Validation: Check for duplicate stage name within this specific process
        if (approvalStageRepository.existsByProcessProcessIdAndStageName(processId, stageDTO.getStageName())) {
            throw new ServiceIllegalStateException("A stage named '" + stageDTO.getStageName() + "' already exists for Process ID " + processId);
        }

        // 2. Map and fetch FK
        ApprovalStage stage = approvalStageMapper.toEntity(stageDTO);

        // Fetch a managed proxy of the parent Process
        Process process = processRepository.getReferenceById(processId);
        stage.setProcess(process);

        // 3. Persist
        ApprovalStage savedStage = approvalStageRepository.save(stage);
        log.info("Created new approval stage '{}' for Process ID: {}", savedStage.getStageName(), processId);

        return approvalStageMapper.toDto(savedStage);
    }

    @Override
    @Transactional
    public ApprovalStageDTO updateStage(Long id, ApprovalStageDTO stageDTO) {
        log.info("Updating Approval Stage with ID: {}", id);

        // 1. Check for the unique 'Billable' rule only if the DTO attempts to set it to TRUE
//        if (Boolean.TRUE.equals(stageDTO.getBillable())) {
//
//            // This query checks if any *other* stage in this process is already billable.
//            boolean conflict = approvalStageRepository.existsBillableStageExceptCurrent(
//                    stageDTO.getProcessId(), // The process being checked
//                    id                      // Exclude the current stage being updated
//            );
//
//            if (conflict) {
//                throw new ServiceIllegalStateException("Only one stage per process can be marked as 'Billable'. A conflict was found.");
//            }
//        }
//
//        // 2. Load Existing Entity
//        ApprovalStage existingStage = approvalStageRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("ApprovalStage", "id", id));
//
//        // Ensure the FK (processId) is not accidentally changed, as this is a non-owning update
//        if (!id.equals(existingStage.getApprovalStageId()) || !stageDTO.getProcessId().equals(existingStage.getProcess().getProcessId())) {
//            // This is a redundant check if we enforce security, but good for validation
//            // throw new ServiceIllegalStateException("Cannot change Process ID or Stage ID during update.");
//        }
//
//        // 3. Update Modifiable Fields (Manual Mapping)
//        existingStage.setStage(stageDTO.getStage());
//        existingStage.setApprovalFlow(stageDTO.getApprovalFlow());
//        existingStage.setResubmitFlow(stageDTO.getResubmitFlow());
//        existingStage.setBillable(stageDTO.getBillable());
//        // Note: createdAt is ignored, updatedAt is handled by @UpdateTimestamp

        // 4. Persist and Return
        ApprovalStage updatedStage = approvalStageRepository.save(approvalStageMapper.toEntity(stageDTO));

        log.info("Stage ID {} updated successfully.", id);
        return approvalStageMapper.toDto(updatedStage);
    }

    @Override
    @Transactional
    public void deleteStage(Long id) {
        // Implementation omitted for brevity
    }

    @Override
    public List<ApprovalStageDTO> getApprovalStagesByProcessId(Long processId) {
        return approvalStageRepository.findByProcessProcessIdOrderByStageNameAsc(processId)
                .stream()
                .map(approvalStageMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalStageDTO> getApprovalStages(String search, Pageable pageable) {
        log.debug("Fetching paginated approval stages. Search: '{}'", search);

        Page<ApprovalStage> stagePage;

        if (search != null && !search.trim().isEmpty()) {
            // Uses the custom repository method to search across multiple fields
            stagePage = approvalStageRepository.findByStageNameContainingIgnoreCaseOrApprovalFLowContainingIgnoreCaseOrRollbackApprovalLevelContainingIgnoreCase(
                    search,
                    search,
                    search,
                    pageable);
        } else {
            // Uses the standard JpaRepository method for basic pagination/sorting
            stagePage = approvalStageRepository.findAll(pageable);
        }

        // Map the Page<Entity> to Page<DTO>
        return stagePage.map(approvalStageMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalStageDTO> findAll() {
        // 1. Fetch data from the repository (returns List<ApprovalStage>)
        List<ApprovalStage> stages = approvalStageRepository.findAll();

        // 2. Use Java Stream API to map every Entity to a DTO and collect the result
        return stages.stream()
                .map(approvalStageMapper::toDto)
                .collect(Collectors.toList());

    }

    /**
     * @param processId
     * @return
     */
    @Override
    public List<ApprovalStage> findByProcessProcessId(Long processId) {
        return  approvalStageRepository.findByProcessProcessIdOrderByStageNameAsc(processId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalStageDTO> getBillableStagesByProcessId(Long processId) {
        log.debug("Fetching billable stages for Process ID: {}", processId);

        // Call the specialized repository method to filter by both FK and Billable=TRUE
        List<ApprovalStage> stages = approvalStageRepository.findByProcessProcessIdAndIsBillableTrue(processId);

        // Convert Entities to DTOs and return
        return approvalStageMapper.toDtoList(stages);
    }
}