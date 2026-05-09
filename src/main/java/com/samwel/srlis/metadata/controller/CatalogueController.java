package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.metadata.dto.CatalogueDTO;
import com.samwel.srlis.metadata.service.CatalogueService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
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
@RequestMapping("/metadata/catalogues")
@RequiredArgsConstructor
@Slf4j
public class CatalogueController {

    private final CatalogueService catalogueService;

    // ----------------------------------------------------------------------
    // 1. READ (List with Pagination/Search)
    // ----------------------------------------------------------------------

    @GetMapping
    public String listCatalogues(
            Model model,
            @PageableDefault(size = 10, sort = "code") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for Catalogue list. Search: {}", search);

        Page<CatalogueDTO> cataloguePage = catalogueService.getCatalogues(search, pageable);

        model.addAttribute("cataloguePage", cataloguePage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", cataloguePage);
        model.addAttribute("menuGroup", "SETTINGS");
        // Extract sort information to maintain state in pagination links
        if (pageable.getSort().isSorted()) {
            model.addAttribute("sortField", pageable.getSort().iterator().next().getProperty());
            model.addAttribute("sortDir", pageable.getSort().iterator().next().getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "code");
            model.addAttribute("sortDir", "asc");
        }

        return "metadata/catalogue-list";
    }

    // ----------------------------------------------------------------------
    // 2. CREATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        log.debug("Showing form for new catalogue creation.");
        model.addAttribute("catalogue", new CatalogueDTO());
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/catalogue-form";
    }

    @PostMapping
    public String createCatalogue(@ModelAttribute("catalogue") CatalogueDTO catalogueDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling creation POST for catalogue: {}", catalogueDTO.getCode());
        try {
            catalogueService.createCatalogue(catalogueDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Catalogue created successfully.");
            return "redirect:/metadata/catalogues";
        } catch (Exception e) {
            log.error("Catalogue creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/metadata/catalogues/new";
        }
    }

    // ----------------------------------------------------------------------
    // 3. UPDATE (Show Form and Handle Submission) - COMPLETED
    // ----------------------------------------------------------------------

    /**
     * GET /metadata/catalogues/{code}/edit : Displays the form pre-filled for editing.
     */
    @GetMapping("/{code}/edit")
    public String showEditForm(@PathVariable("code") String code, Model model, RedirectAttributes redirectAttributes) {
        log.debug("Showing edit form for catalogue code: {}", code);
        try {
            CatalogueDTO catalogue = catalogueService.getCatalogueByCode(code);
            model.addAttribute("catalogue", catalogue);
            return "metadata/catalogue-form";
        } catch (ResourceNotFoundException e) {
            log.warn("Attempted to edit non-existent catalogue: {}", code);
            redirectAttributes.addFlashAttribute("errorMessage", "Catalogue not found.");
            return "redirect:/metadata/catalogues";
        }
    }

    /**
     * POST /metadata/catalogues/{code} : Handles form submission to update an existing Catalogue.
     */
    @PostMapping("/{code}")
    public String updateCatalogue(@PathVariable("code") String code, @ModelAttribute("catalogue") CatalogueDTO catalogueDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling update POST for catalogue code: {}", code);
        try {
            catalogueService.updateCatalogue(code, catalogueDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Catalogue updated successfully.");
            return "redirect:/metadata/catalogues";
        } catch (Exception e) {
            log.error("Catalogue update failed for {}: {}", code, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            return "redirect:/metadata/catalogues/" + code + "/edit";
        }
    }

    // ----------------------------------------------------------------------
    // 4. DELETE (Soft Delete via GET link) - COMPLETED
    // ----------------------------------------------------------------------

    /**
     * GET /metadata/catalogues/{code}/delete : Performs a soft delete and redirects.
     */
    @GetMapping("/{code}/delete")
    public String deleteCatalogue(@PathVariable("code") String code, RedirectAttributes redirectAttributes) {
        log.warn("Handling soft delete request for catalogue code: {}", code);
        try {
            catalogueService.deleteCatalogue(code);
            redirectAttributes.addFlashAttribute("successMessage", "Catalogue successfully soft-deleted.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Catalogue not found for deletion.");
        }
        return "redirect:/metadata/catalogues";
    }

    @GetMapping("/dashboard")
    public String Dashboard() {
        return "metadata/metadata-dashboard";
    }
}