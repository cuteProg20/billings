package com.samwel.srlis.workflow.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.dto.ApprovalStageDTO;
import com.samwel.srlis.workflow.dto.ProcessDTO;
import com.samwel.srlis.workflow.mapper.ApprovalStageMapper;
import com.samwel.srlis.workflow.service.ApprovalStageService;
import com.samwel.srlis.workflow.service.ProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/workflows/approval-stages")
@RequiredArgsConstructor
@Slf4j
public class ApprovalStageController {

    private final ApprovalStageService approvalStageService;
    private final ApprovalStageMapper approvalStageMapper;
    private final ProcessService processService;

    /**
     * GET /workflows/approval-stages: Displays the list with pagination, sorting,
     * and search.
     */
    @GetMapping
    public String listApprovalStages(
            Model model,
            @PageableDefault(size = 10, sort = "level") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for approval stages list. Search: {}", search);

        Page<ApprovalStageDTO> stagePage = approvalStageService.getApprovalStages(search, pageable);

        model.addAttribute("stagePage", stagePage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", stagePage);

        log.info("Loaded {} approval stages for page {}", stagePage.getContent().size(), pageable.getPageNumber());
        return "/workflow/approval-stage-by-process-list";
    }

    // Assuming the method signature is fixed to include Pageable for proper
    // pagination
    @GetMapping("/list/{processId}")
    public String listStagesByProcess(
            Model model,
            @PathVariable Long processId,
            @PageableDefault(size = 10, sort = "stage") Pageable pageable) { // ⬅️ Pageable added

        // --- Data Retrieval ---

        // 1. Fetch the full list of stages filtered by the FK (processId)
        // NOTE: This call should ideally return Page<DTO>, but we use the List method
        // for simplicity
        List<ApprovalStageDTO> stageList = approvalStageMapper
                .toDtoList(approvalStageService.findByProcessProcessId(processId));

        // 2. Convert the List to a Paginated Page (CRITICAL STEP)
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), stageList.size());

        Page<ApprovalStageDTO> stagePage = new PageImpl<>(
                stageList.subList(start, end),
                pageable,
                stageList.size() // Total number of elements in the unfiltered list
        );

        // 3. Fetch parent context
        ProcessDTO parentProcess = processService.getProcessById(processId);

        // --- Populate Model ---

        model.addAttribute("parentProcess", parentProcess);
        model.addAttribute("stagePage", stagePage);
        model.addAttribute("stages", stagePage.getContent()); // Now safe because stagePage is non-null

        // Note: Add logic to pass back pagination/sort attributes if needed for
        // Thymeleaf links
        // model.addAttribute("sort", pageable.getSort().toString().replace(": ", ","));

        return "workflow/approval-stage-by-process-list";
    }

    /**
     * GET /workflows/approval-stages/new: Displays the form to create a new stage.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("stage", new ApprovalStageDTO());
        // model.addAttribute("processes", approvalStageService.getByProcessId(null));
        // NOTE: In a real app, you would also load a list of Processes here for a
        // dropdown.
        return "workflow/approval-stage-form";
    }

    /**
     * POST /workflows/approval-stages: Handles form submission to create a new
     * stage.
     */
    @PostMapping
    public String createApprovalStage(@ModelAttribute("stage") ApprovalStageDTO stageDTO,
            RedirectAttributes redirectAttributes) {
        log.info("Handling POST request to create stage for process ID: {}", stageDTO.getProcessId());
        try {
            approvalStageService.createStage(stageDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Approval Stage created successfully.");
            return "redirect:/workflows/approval-stages";
        } catch (Exception e) {
            log.error("Stage creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/workflows/approval-stages/new";
        }
    }

    // ====================================================================
    // 5. UPDATE (POST /workflows/approval-stages/edit/{id})
    // ====================================================================

    @GetMapping("/edit/{approvalStageId}")
    public String updateApprovalStage(
            @PathVariable Long approvalStageId,
            RedirectAttributes redirectAttributes) {
        ApprovalStageDTO approvalStageDTO = approvalStageService.getStageById(approvalStageId);
        try {
            // Safety check: ensure path ID matches DTO ID (Assuming DTO has getId())
            List<ApprovalStageDTO> approvalStageDTOs = approvalStageService.getBillableStagesByProcessId(approvalStageDTO.getProcessId());
            if (approvalStageDTOs.size() == 1) {
                ApprovalStageDTO assignedBillable =  approvalStageDTOs.iterator().next();

                assignedBillable.setIsBillable(Boolean.FALSE.booleanValue());
                approvalStageService.updateStage(assignedBillable.getApprovalStageId(), assignedBillable);

                approvalStageDTO.setIsBillable(Boolean.TRUE.booleanValue());
                approvalStageService.updateStage(approvalStageDTO.getApprovalStageId(), approvalStageDTO);

                redirectAttributes.addFlashAttribute("successMessage", "Approval Stage updated successfully.");

            } else {
                throw new IllegalArgumentException("Path ID does not match form ID.");
            }
            // Redirect back to the list filtered by the parent process
            return "redirect:/workflows/approval-stages/list/" + approvalStageDTO.getProcessId();
        } catch (RuntimeException e) {
            log.error("Stage update failed for ID {}: {}", approvalStageId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            // Preserve input and redirect back to the GET edit form
            redirectAttributes.addFlashAttribute("stage", "stageDTO");
            return "redirect:/workflows/approval-stages/list/" + approvalStageDTO.getProcessId();
        }
    }
}