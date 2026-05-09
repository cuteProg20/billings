package com.samwel.srlis.workflow.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import com.samwel.srlis.workflow.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/workflows/documents")
@RequiredArgsConstructor
@Slf4j
public class DocumentController {

    private final DocumentService documentService;

    /**
     * GET /workflows/documents : Displays the list with pagination, sorting, and search.
     */
    @GetMapping
    public String listDocuments(
            Model model,
            @PageableDefault(size = 10, sort = "title") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for document list. Search: {}", search);
        Page<DocumentDTO> documentPage = documentService.getDocuments(search, pageable);

        model.addAttribute("documentPage", documentPage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", documentPage); // Primary reference for pagination
        model.addAttribute("menuGroup", "SETTINGS");

        // Extracting sort info for table headers and link persistence
        if (pageable.getSort().isSorted()) {
            model.addAttribute("sortField", pageable.getSort().iterator().next().getProperty());
            model.addAttribute("sortDir", pageable.getSort().iterator().next().getDirection().name().toLowerCase());
            model.addAttribute("reverseSortDir",
                    pageable.getSort().iterator().next().getDirection().isAscending() ? "desc" : "asc");
        }

        return "/workflow/document-list";
    }

    /**
     * GET /workflows/documents/new : Displays the form for adding a new document.
     */
    @GetMapping("/new")
    public String newDocumentForm(Model model) {
        // Provide an empty DTO to bind to the form
        model.addAttribute("document", new DocumentDTO());
        model.addAttribute("documentFormats", Document.DocumentFormat.values());
        model.addAttribute("documentTypes", Document.DocumentType.values());
        model.addAttribute("menuGroup", "SETTINGS");
        return "workflow/document-form";
    }

    /**
     * POST /workflows/documents : Handles form submission for both **creation** (ID is null) and **update** (ID is present).
     * We consolidate create and update logic here for Thymeleaf's POST method submission from one form.
     */
    @PostMapping
    public String saveDocument(@ModelAttribute("document") DocumentDTO documentDTO, RedirectAttributes redirectAttributes) {
        String action = documentDTO.getDocumentId() == null ? "create" : "update";
        log.info("Handling {} POST for document: {}", action, documentDTO.getTitle());

        try {
            if (documentDTO.getDocumentId() == null) {
                // Creation
                documentService.createDocument(documentDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Document created successfully.");
            } else {
                // Update - Note: This relies on the form passing the ID in a hidden field.
                documentService.updateDocument(documentDTO.getDocumentId(), documentDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Document updated successfully.");
            }
            return "redirect:/workflows/documents";
        } catch (IllegalArgumentException | ResourceNotFoundException e) {
            log.error("Document {} failed: {}", action, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            // Redirect back to the form if it fails
            if (action.equals("create")) {
                return "redirect:/workflows/documents/new";
            } else {
                return "redirect:/workflows/documents/" + documentDTO.getDocumentId() + "/edit";
            }
        }
    }

    /**
     * GET /workflows/documents/{id}/edit : Displays the form for editing an existing document.
     */
    @GetMapping("/{id}/edit")
    public String editDocumentForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            DocumentDTO documentDTO = documentService.getDocumentById(id);
            model.addAttribute("document", documentDTO);
            model.addAttribute("documentFormats", Document.DocumentFormat.values());
            model.addAttribute("menuGroup", "SETTINGS");
            return "workflow/document-form";
        } catch (ResourceNotFoundException e) {
            log.warn("Attempted to edit non-existent document ID: {}", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Document not found.");
            return "redirect:/workflows/documents";
        }
    }

    // --- D: Delete ---

    /**
     * POST /workflows/documents/{id} (using hidden field `_method=delete`): Handles document deletion.
     * Note: This endpoint is typically handled via a POST request with a hidden method field in Thymeleaf.
     */
    @PostMapping("/{id}")
    public String deleteDocument(@PathVariable Long id, @RequestParam(value = "_method", required = false) String method, RedirectAttributes redirectAttributes) {
        if ("delete".equalsIgnoreCase(method)) {
            log.info("Handling DELETE request for document ID: {}", id);
            try {
                documentService.deleteDocument(id);
                redirectAttributes.addFlashAttribute("successMessage", "Document deleted successfully.");
            } catch (ResourceNotFoundException e) {
                log.error("Deletion failed for document ID {}: {}", id, e.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            } catch (Exception e) {
                log.error("Deletion failed for document ID {}: {}", id, e.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage", "Deletion failed due to an unexpected error.");
            }
        } else {
            return "redirect:/workflows/documents";
        }
        return "redirect:/workflows/documents";
    }
}