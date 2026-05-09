package com.samwel.srlis.finance.controller;

import com.samwel.srlis.finance.dto.FeeTypeDTO;
import com.samwel.srlis.finance.service.FeeTypeService;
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
@RequestMapping("/finance/fee-types")
@RequiredArgsConstructor
@Slf4j
public class FeeTypeController {

    private final FeeTypeService feeTypeService;

    // ----------------------------------------------------------------------
    // 1. READ (List with Pagination/Search)
    // ----------------------------------------------------------------------

    @GetMapping
    public String listFeeTypes(
            Model model,
            @PageableDefault(size = 10, sort = "gfsCode") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for FeeType list. Search: {}", search);

        Page<FeeTypeDTO> feeTypePage = feeTypeService.getFeeTypes(search, pageable);

        // Metadata for the table loop and pagination logic
        model.addAttribute("feeTypePage", feeTypePage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", feeTypePage); // Primary reference for UI
        model.addAttribute("menuGroup", "BILLING");

        // Extract sort info so links can maintain the current sort state
        if (pageable.getSort().isSorted()) {
            model.addAttribute("sortField", pageable.getSort().iterator().next().getProperty());
            model.addAttribute("sortDir", pageable.getSort().iterator().next().getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "gfsCode");
            model.addAttribute("sortDir", "asc");
        }

        return "finance/fee-type-list";
    }

    // ----------------------------------------------------------------------
    // 2. CREATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    /**
     * GET /finance/fee-types/new : Displays the form to create a new FeeType.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        log.debug("Showing form for new FeeType creation.");
        model.addAttribute("feeType", new FeeTypeDTO());
        model.addAttribute("menuGroup", "BILLING");
        return "finance/fee-type-form";
    }

    /**
     * POST /finance/fee-types : Handles form submission to create a new FeeType.
     */
    @PostMapping
    public String createFeeType(@ModelAttribute("feeType") FeeTypeDTO feeTypeDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling creation POST for FeeType GFS Code: {}", feeTypeDTO.getGfsCode());
        try {
            feeTypeService.createFeeType(feeTypeDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Fee Type created successfully.");
            return "redirect:/finance/fee-types";
        } catch (IllegalArgumentException e) {
            log.error("FeeType creation failed due to validation: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/finance/fee-types/new";
        }
    }

    // ----------------------------------------------------------------------
    // 3. UPDATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    /**
     * GET /finance/fee-types/{gfsCode}/edit : Displays the form pre-filled for editing.
     */
    @GetMapping("/{gfsCode}/edit")
    public String showEditForm(@PathVariable("gfsCode") String gfsCode, Model model, RedirectAttributes redirectAttributes) {
        log.debug("Showing edit form for FeeType GFS Code: {}", gfsCode);
        try {
            FeeTypeDTO feeType = feeTypeService.getFeeTypeByGfsCode(gfsCode);
            model.addAttribute("feeType", feeType);
            model.addAttribute("menuGroup", "BILLING");
            return "finance/fee-type-form";
        } catch (ResourceNotFoundException e) {
            log.warn("Attempted to edit non-existent FeeType: {}", gfsCode);
            redirectAttributes.addFlashAttribute("errorMessage", "Fee Type not found.");
            return "redirect:/finance/fee-types";
        }
    }

    /**
     * POST /finance/fee-types/{gfsCode} : Handles form submission to update an existing FeeType.
     */
    @PostMapping("/{gfsCode}")
    public String updateFeeType(@PathVariable("gfsCode") String gfsCode, @ModelAttribute("feeType") FeeTypeDTO feeTypeDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling update POST for FeeType GFS Code: {}", gfsCode);
        try {
            // Note: The PK (gfsCode) is passed via the PathVariable for update safety
            feeTypeService.updateFeeType(gfsCode, feeTypeDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Fee Type updated successfully.");
            return "redirect:/finance/fee-types";
        } catch (Exception e) {
            log.error("FeeType update failed for {}: {}", gfsCode, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            return "redirect:/finance/fee-types/" + gfsCode + "/edit";
        }
    }

    // ----------------------------------------------------------------------
    // 4. DELETE (Soft Delete via GET link)
    // ----------------------------------------------------------------------

    /**
     * GET /finance/fee-types/{gfsCode}/delete : Performs a soft delete and redirects.
     */
    @GetMapping("/{gfsCode}/delete")
    public String deleteFeeType(@PathVariable("gfsCode") String gfsCode, RedirectAttributes redirectAttributes) {
        log.warn("Handling soft delete request for FeeType GFS Code: {}", gfsCode);
        try {
            feeTypeService.deleteFeeType(gfsCode);
            redirectAttributes.addFlashAttribute("successMessage", "Fee Type soft-deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Fee Type not found for deletion.");
        }
        return "redirect:/finance/fee-types";
    }

    @GetMapping("/dashboard")
    public String Dashboard() {
        return "finance/finance-dashboard";
    }
}