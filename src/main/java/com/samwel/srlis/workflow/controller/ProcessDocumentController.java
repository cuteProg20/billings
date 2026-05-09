package com.samwel.srlis.workflow.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import com.samwel.srlis.workflow.mapper.DocumentMapper;
import com.samwel.srlis.workflow.repository.DocumentRepository;
import com.samwel.srlis.workflow.repository.ProcessDocumentRepository;
import com.samwel.srlis.workflow.service.DocumentService;
import com.samwel.srlis.workflow.service.ProcessDocumentService;
import com.samwel.srlis.workflow.dto.ProcessDTO;
import com.samwel.srlis.workflow.service.ProcessService; // Needed for context
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/workflows/process-documents") // Base path for MVC management
@RequiredArgsConstructor
@Slf4j
public class ProcessDocumentController {

    private final ProcessDocumentService processDocumentService;
    private final ProcessService processService;
    private final DocumentService documentService;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;

    // ====================================================================
    // 1. LIST LINKS BY PROCESS ID (GET /process-documents/process/{id})
    // ====================================================================

    /**
     * GET /workflows/process-documents/process/{processId} :
     * Retrieves and displays all documents linked to a specific process.
     * This serves as the dedicated list view for the junction entity.
     */

    @GetMapping("/process/{processId}")
    public String listLinksByProcessId(
            @PathVariable("processId") Long processId,
            Model model) {

        log.debug("GET request for documents linked to Process ID: {}", processId);

        // 1. Fetch Process (Parent Context)
        ProcessDTO parentProcess = processService.getProcessById(processId);
        model.addAttribute("parentProcess", parentProcess);

        // 2. Fetch Junction Links (List<ProcessDocumentDTO>)
        List<ProcessDocumentDTO> processDocumentLinks = processDocumentService.getLinksByProcessId(processId);

        // 3. Extract Document IDs Efficiently
        List<Long> documentIds = processDocumentLinks.stream()
                .map(ProcessDocumentDTO::getDocumentId)
                .toList();

        Set<Long> linkedIdSet = documentIds.stream().collect(Collectors.toSet());
        model.addAttribute("linkedIdSet", linkedIdSet); // ⬅️ THIS IS WHAT THE TEMPLATE NEEDS

        // 4. Batch fetch all currently linked documents (for the read-only table)
        List<DocumentDTO> linkedDocuments = documentIds.isEmpty()
                ? List.of()
                : documentService.getDocumentsByIds(documentIds);

        model.addAttribute("linkedDocuments", linkedDocuments);

        // 5. Fetch ALL available documents (for the assignment checklist)
        model.addAttribute("availableDocuments", documentService.findAllDocuments());

        // 6. Pass the junction links (optional, for deletion forms)
        model.addAttribute("processDocumentLinks", processDocumentLinks);
        model.addAttribute("menuGroup", "SETTINGS");

        return "workflow/process-document-list";
    }

    @PostMapping("/processes/{processId}/documents/remove")
    public String removeDocumentLink(
            @PathVariable Long processId,
            @RequestParam Long documentId,
            RedirectAttributes redirectAttributes) {

        processDocumentService.removeLink(processId, documentId);
        redirectAttributes.addFlashAttribute("message", "Document removed successfully");
        return "redirect:/processes/" + processId + "/documents";
    }

    // Add multiple selected documents
    @PostMapping("/processes/{processId}/documents/add")
    public String addDocumentLinks(
            @PathVariable Long processId,
            @RequestParam(required = false) List<Long> documentIds,
            RedirectAttributes redirectAttributes) {

        if (documentIds == null || documentIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No documents selected");
        } else {
            processDocumentService.addLinks(processId, documentIds);
            redirectAttributes.addFlashAttribute("message",
                    documentIds.size() + " document(s) added successfully");
        }
        return "redirect:/processes/" + processId + "/documents";
    }

    // ====================================================================
    // 2. CREATE LINK (POST /process-documents) - Used for adding single links via
    // form
    // ====================================================================

    /**
     * POST /workflows/process-documents : Handles form submission to create a new
     * link.
     * Maps form data (processId, documentId) via @ModelAttribute.
     */
    @PostMapping
    public String createLink(@ModelAttribute("link") ProcessDocumentDTO dto,
                             @RequestParam(value = "documentIds", required = false) List<Long> documentIds,
            RedirectAttributes redirectAttributes) {
        try {
            System.out.println("The process ID is " + dto.getProcessId());
            System.out.println("The Document ID is " + documentIds.size());

            if (documentIds != null && !documentIds.isEmpty()) {
                processDocumentService.createLink(dto, documentIds);
                redirectAttributes.addFlashAttribute("successMessage", "Document link created successfully.");

                // Redirect back to the list of links for that process
                return "redirect:/workflows/process-documents/process/" + dto.getProcessId();
            }
            else {
            // Handle case where nothing was selected workflows/process
                return "redirect:/workflows/processes";
            }
        } catch (RuntimeException e) {
            log.error("Failed to create link: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

            // Redirect back to a safe page or the form
            return "redirect:/workflows/process-documents/process/" + dto.getProcessId();
        }
    }
}