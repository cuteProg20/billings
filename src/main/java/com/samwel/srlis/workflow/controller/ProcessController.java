package com.samwel.srlis.workflow.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.dto.ProcessDTO;
import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import com.samwel.srlis.workflow.repository.DocumentRepository;
import com.samwel.srlis.workflow.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
@RequestMapping("/workflows/processes")
@RequiredArgsConstructor
@Slf4j
public class ProcessController {

    private final ProcessService processService;
    private final DocumentService documentService;
    private final ApprovalStageService approvalStageService;
    private final ProcessDocumentService processDocumentService;
    private final DocumentRepository documentRepository;

    @GetMapping
    public String listProcesses(
            Model model,
            @PageableDefault(sort = {"name"}) Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("Request received for process list. Search: {}", search);
        Page<ProcessDTO> processPage = processService.getProcesses(search, pageable);

        model.addAttribute("processPage", processPage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", processPage);
        model.addAttribute("menuGroup", "SETTINGS");
        return "workflow/process-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        log.debug("Showing form for new process creation.");
        model.addAttribute("process", new ProcessDTO());
        model.addAttribute("menuGroup", "SETTINGS");
        return "workflow/process-form";
    }

    @PostMapping
    public String createProcess(@ModelAttribute("process") ProcessDTO processDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling creation POST for process: {}", processDTO.getName());
        try {
            processService.createProcess(processDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Process created successfully.");
            return "redirect:/workflows/processes";
        } catch (IllegalArgumentException e) {
            log.error("Process creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/workflows/processes/new";
        }
    }

    @GetMapping("/edit/{processId}")
    public String showEditForm(@PathVariable("processId") Long processId, Model model) {
        log.debug("Showing edit form for process ID: {}", processId);
        ProcessDTO process = processService.getProcessById(processId);
        model.addAttribute("stages", approvalStageService.getApprovalStagesByProcessId(processId));
        model.addAttribute("required-documents", processDocumentService.getLinksByProcessId(processId));
        model.addAttribute("all-documents", documentRepository.findAll());
        model.addAttribute("documents", documentService.findAllDocuments());
        model.addAttribute("process", process);
        model.addAttribute("menuGroup", "SETTINGS");
        return "workflow/process-form";
    }

    @PostMapping("/edit/{processId}")
    public String updateProcess(@PathVariable("processId") Long processId, @ModelAttribute("process") ProcessDTO processDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling update POST for process ID: {}", processId);
        processService.updateProcess(processId, processDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Process updated successfully.");
        return "redirect:/workflows/processes";
    }

    @GetMapping("/delete/{processId}")
    public String deleteProcess(@PathVariable("processId") Long processId, RedirectAttributes redirectAttributes) {
        log.warn("Handling delete request for process ID: {}", processId);
        processService.deleteProcess(processId);
        redirectAttributes.addFlashAttribute("successMessage", "Process soft-deleted successfully.");
        return "redirect:/workflows/processes";
    }

    // ====================================================================
    // 1. DOCUMENT ASSIGNMENT (GET /workflows/processes/{id}/assign-documents)
    // ====================================================================

    @GetMapping("/assign-documents/{processId}")
    public String assignRequiredDocumentShowForm(
            @PathVariable("processId") Long processId,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Check for flash attributes first (e.g., from failed POST)
        if (!model.containsAttribute("process")) {
            try {
                ProcessDTO process = processService.getProcessById(processId);
                model.addAttribute("process", process);
                model.addAttribute("menuGroup", "SETTINGS");
            } catch (ResourceNotFoundException e) {
                log.warn("Attempted to access assignment for non-existent process ID: {}", processId);
                redirectAttributes.addFlashAttribute("errorMessage", "Process not found.");
                return "redirect:/workflows/processes";
            }
        }

        // --- Load Data for the Checklist ---

        // 1. Load ALL available documents for the checklist loop (List<DocumentDTO>)
        List<DocumentDTO> allDocuments = documentService.findAllDocuments();
        model.addAttribute("allDocuments", allDocuments);

        // 2. Load Assignment DTO (handles pre-selection and form submission IDs)
        if (!model.containsAttribute("assignmentForm")) {
            // Service method fetches the list of IDs currently assigned to this process
            ProcessDocumentDTO assignmentDTO = processService.getAssignmentDTOForProcess(processId);
            model.addAttribute("assignmentForm", assignmentDTO);
            model.addAttribute("menuGroup", "SETTINGS");
        }

        // Return the main edit form, but set the Documents tab as active (requires JS in the template)
        return "workflow/process-form";
    }

    // ====================================================================
    // 2. DOCUMENT ASSIGNMENT (POST /workflows/processes/{id}/assign-documents)
    // ====================================================================

    @PostMapping("/{processId}/assign-documents")
    public String assignDocuments(
            @PathVariable("processId") Long processId,
            @ModelAttribute("assignmentForm") ProcessDocumentDTO assignmentDTO, // ⬅️ USE ASSIGNMENT DTO
            RedirectAttributes redirectAttributes) {

        log.info("Updating document assignments for Process ID: {}", processId);

        try {
            // 1. Safety Check (Ensure routing ID matches form ID)
            if (!processId.equals(assignmentDTO.getProcessId())) {
                throw new IllegalArgumentException("Routing error: Process IDs do not match.");
            }

            // 2. Call service and pass the LIST of IDs from the DTO
            // NOTE: The service method signature expects List<Long>
            processService.updateProcessDocuments(processId, assignmentDTO.getDocumentIds());

            redirectAttributes.addFlashAttribute("successMessage", "Document requirements updated successfully.");

            // Redirect back to the edit hub
            return "redirect:/workflows/processes/" + processId + "/edit";

        } catch (RuntimeException e) {
            log.error("Error saving document assignments for Process ID {}: {}", processId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

            // Preserve form state on failure (pass the failed DTO back)
            redirectAttributes.addFlashAttribute("assignmentForm", assignmentDTO);

            // Redirect back to the GET assignment handler
            return "redirect:/workflows/processes/{id}/assign-documents";
        }
    }


    // ====================================================================
    // 4. APPROVAL STAGE MANAGEMENT (External Creation)
    // ====================================================================

    /**
     * GET /workflows/processes/{id}/add-stage : Redirects to the dedicated Stage Creation form,
     * carrying the processId as a query parameter.
     */
    @GetMapping("/add-stage/{processId}")
    public String redirectToCreateApprovalStage(@PathVariable("processId") Long processId) {

        log.debug("Redirecting to stage creation for Process ID: {}", processId);

        return "redirect:/workflows/approval-stages/new?processId=" + processId;
    }
}