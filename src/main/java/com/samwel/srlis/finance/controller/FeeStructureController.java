package com.samwel.srlis.finance.controller;

import com.samwel.srlis.finance.dto.FeeStructureDTO;
import com.samwel.srlis.finance.service.FeeStructureService;
import com.samwel.srlis.finance.service.FeeTypeService;
import com.samwel.srlis.finance.service.OfferingService;
import com.samwel.srlis.workflow.service.ProcessService;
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

import java.util.List;

@Controller
@RequestMapping("/finance/fee-structures")
@RequiredArgsConstructor
@Slf4j
public class FeeStructureController {

    private final FeeStructureService feeStructureService;
    private final FeeTypeService feeTypeService;
    private final OfferingService offeringService;

    // ----------------------------------------------------------------------
    // 1. READ (List View)
    // ----------------------------------------------------------------------

    @GetMapping
    public String listFeeStructures(
            Model model,
            @PageableDefault(size = 10, sort = "feeStructureId") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for Fee Structure list. Search: {}", search);

        Page<FeeStructureDTO> structurePage = feeStructureService.getFeeStructures(search, pageable);

        // Metadata for table rows and pagination logic
        model.addAttribute("structurePage", structurePage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", structurePage); // Primary reference
        model.addAttribute("menuGroup", "BILLING");

        // Extract sort information to maintain state in pagination links
        if (pageable.getSort().isSorted()) {
            model.addAttribute("sortField", pageable.getSort().iterator().next().getProperty());
            model.addAttribute("sortDir", pageable.getSort().iterator().next().getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "feeStructureId");
            model.addAttribute("sortDir", "asc");
        }

        return "finance/fee-structure-list";
    }

    // ----------------------------------------------------------------------
    // 2. CREATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    @GetMapping("/new")
    public String showCreateForm(Model model, @PageableDefault(size = 100) Pageable pageable) {
        model.addAttribute("feeStructure", new FeeStructureDTO());
        model.addAttribute("menuGroup", "BILLING");

        // Load dependencies for dropdowns
        model.addAttribute("feeTypes", feeTypeService.getFeeTypes(null, pageable).getContent());
        model.addAttribute("offerings", offeringService.findAllOfferings());

        return "finance/fee-structure-form";
    }

    /**
     * POST /finance/fee-structures : Handles form submission for creation.
     * FIX: Rely ONLY on @ModelAttribute for binding the FeeStructureDTO.
     */
    @PostMapping
    public String createFeeStructure(
            @ModelAttribute("feeStructure") FeeStructureDTO feeStructureDTO,
            RedirectAttributes redirectAttributes) {

        log.info("Handling creation POST for FeeStructure.");
        try {
            // NOTE: Service method must be updated to ONLY accept the DTO now
            feeStructureService.createFeeStructure(feeStructureDTO, feeStructureDTO.getOfferingId());
            redirectAttributes.addFlashAttribute("successMessage", "Fee Structure created successfully.");
            return "redirect:/finance/fee-structures";
        } catch (Exception e) {
            log.error("FeeStructure creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Creation failed: " + e.getMessage());
            return "redirect:/finance/fee-structures/new";
        }
    }

    // ----------------------------------------------------------------------
    // 3. UPDATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes, @PageableDefault(size = 100) Pageable pageable) {
        try {
            FeeStructureDTO feeStructure = feeStructureService.getFeeStructureById(id);
            model.addAttribute("feeStructure", feeStructure);

            // Load dependencies for dropdowns
            model.addAttribute("feeTypes", feeTypeService.getFeeTypes(null, pageable).getContent());
            model.addAttribute("processes", offeringService.findAllOfferings());
            model.addAttribute("menuGroup", "BILLING");

            return "finance/fee-structure-form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Fee Structure not found.");
            return "redirect:/finance/fee-structures";
        }
    }

    /**
     * POST /finance/fee-structures/{id} : Handles form submission for update.
     */
    @PostMapping("/{id}")
    public String updateFeeStructure(
            @PathVariable("id") Long id,
            @ModelAttribute("feeStructure") FeeStructureDTO feeStructureDTO,
            RedirectAttributes redirectAttributes) {

        log.info("Handling update POST for FeeStructure ID: {}", id);
        try {
            // NOTE: Service method must be updated to ONLY accept the DTO now
            feeStructureService.updateFeeStructure(feeStructureDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Fee Structure updated successfully.");
            return "redirect:/finance/fee-structures";
        } catch (Exception e) {
            log.error("FeeStructure update failed for {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            return "redirect:/finance/fee-structures/" + id + "/edit";
        }
    }

    // ----------------------------------------------------------------------
    // 4. DELETE (Soft Delete)
    // ----------------------------------------------------------------------

    @GetMapping("/{id}/delete")
    public String deleteFeeStructure(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            feeStructureService.deleteFeeStructure(id);
            redirectAttributes.addFlashAttribute("successMessage", "Fee Structure soft-deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Fee Structure not found for deletion.");
        }
        return "redirect:/finance/fee-structures";
    }
}