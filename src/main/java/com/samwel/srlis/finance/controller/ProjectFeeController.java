package com.samwel.srlis.finance.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.finance.dto.ProjectFeeDTO;
import com.samwel.srlis.finance.service.FeeTypeService;
import com.samwel.srlis.finance.service.ProjectFeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finance/project-fees")
@RequiredArgsConstructor
public class ProjectFeeController {

    private final ProjectFeeService projectFeeService;
    private final FeeTypeService feeTypeService;

    // --- Template and Redirect Constants (Updated for dedicated pages) ---
    private static final String REDIRECT_LIST = "redirect:/finance/project-fees";
    private static final String TEMPLATE_LIST = "finance/project-fees-list"; // NEW LIST TEMPLATE
    private static final String TEMPLATE_FORM = "finance/project-fees-form"; // NEW FORM TEMPLATE

    // --- Helper class for search parameters ---
    public record SearchParams(String feeTypeGfccode, Double minAmount,
                               Double maxAmount, Double rate, String status) {}

    // -------------------------------------------------------------------
    // 1. List View & Search Handler
    // -------------------------------------------------------------------
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "projectFeeId,asc") String sort,
            @RequestParam(required = false) String feeTypeGfccode,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(required = false) Double rate,
            @RequestParam(required = false) String status,
            Model model) {

        String[] parts = sort.split(",");
        Sort.Direction direction = parts[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortOrder = Sort.by(direction, parts[0]);

        Pageable pageable = PageRequest.of(page, size, sortOrder);

        Page<ProjectFeeDTO> feePage = projectFeeService.search(
                feeTypeGfccode, minAmount, maxAmount, rate, status, pageable);

        // Metadata for the table and loop
        model.addAttribute("page", feePage);
        model.addAttribute("fees", feePage.getContent());

        // Dropdown data
        model.addAttribute("feeTypes", feeTypeService.getAllForDropdown());

        // Preserve Search/Filter State
        model.addAttribute("feeTypeGfccode", feeTypeGfccode);
        model.addAttribute("minAmount", minAmount);
        model.addAttribute("maxAmount", maxAmount);
        model.addAttribute("rate", rate);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        model.addAttribute("pageSize", size);
        model.addAttribute("menuGroup", "BILLING");

        return TEMPLATE_LIST;
    }

    // -------------------------------------------------------------------
    // 2. Show Form (Dedicated Page for Create/Edit)
    // -------------------------------------------------------------------
    @GetMapping({"/new", "/edit/{id}"})
    public String showForm(@PathVariable(required = false) Long id, Model model) {
        ProjectFeeDTO dto;

        if (model.containsAttribute("projectFee")) {
            // Case 1: Validation failed on submission, DTO is flashed back
            dto = (ProjectFeeDTO) model.getAttribute("projectFee");
        } else if (id != null) {
            // Case 2: Edit existing record
            try {
                dto = projectFeeService.getById(id);
            } catch (ResourceNotFoundException e) {
                // If resource not found, redirect gracefully
                return REDIRECT_LIST;
            }
        } else {
            // Case 3: Create new record
            dto = new ProjectFeeDTO();
            dto.setStatus("ACTIVE");
        }

        model.addAttribute("projectFee", dto);
        model.addAttribute("feeTypes", feeTypeService.getAllForDropdown());
        model.addAttribute("menuGroup", "BILLING");

        return TEMPLATE_FORM;
    }

    // -------------------------------------------------------------------
    // 3. Save/Update Fee (Handles redirect to form on error)
    // -------------------------------------------------------------------
    @PostMapping
    public String save(@Valid @ModelAttribute("projectFee") ProjectFeeDTO dto,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            // Flash errors and DTO back, redirect to the form page
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.projectFee", result);
            redirectAttributes.addFlashAttribute("projectFee", dto);

            if (dto.getProjectFeeId() != null) {
                return "redirect:/finance/project-fees/edit/" + dto.getProjectFeeId();
            } else {
                return "redirect:/finance/project-fees/new";
            }
        }

        if (dto.getProjectFeeId() == null) {
            projectFeeService.create(dto);
            redirectAttributes.addFlashAttribute("message", "Project Fee created successfully!");
        } else {
            projectFeeService.update(dto.getProjectFeeId(), dto);
            redirectAttributes.addFlashAttribute("message", "Project Fee updated successfully!");
        }

        return REDIRECT_LIST;
    }

    // -------------------------------------------------------------------
    // 4. Delete Fee
    // -------------------------------------------------------------------
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            projectFeeService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Project Fee deleted successfully!");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return REDIRECT_LIST;
    }
}