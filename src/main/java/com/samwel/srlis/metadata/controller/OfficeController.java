package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.metadata.dto.OfficeDTO;
import com.samwel.srlis.metadata.dto.InstitutionDTO;
import com.samwel.srlis.metadata.dto.RegionDTO;
import com.samwel.srlis.metadata.service.OfficeService;
import com.samwel.srlis.metadata.service.InstitutionService;
import com.samwel.srlis.metadata.service.RegionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/metadata/offices")
@RequiredArgsConstructor
@Slf4j
public class OfficeController {

    private final OfficeService officeService;
    private final InstitutionService institutionService;
    private final RegionService regionService;

    // ====================================================================
    // 1. LIST & SEARCH (GET /metadata/offices)
    // ====================================================================

    @GetMapping
    public String listOffices(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Long institutionId
    ) {
        // Convert UI 1-based index to Spring Data 0-based index
        Page<OfficeDTO> officePage = officeService.findPaginated(page - 1, size, sortField, sortDir, keyword, institutionId);

        // List for the table rows
        model.addAttribute("offices", officePage.getContent());

        // Pagination Metadata (Required for the UI)
        model.addAttribute("officePage", officePage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", officePage.getTotalPages());
        model.addAttribute("totalItems", officePage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("menuGroup", "SETTINGS");

        // Sorting & Filtering State
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("parentInstitutionId", institutionId);

        return "metadata/offices-list";
    }

    // ====================================================================
    // 2. CREATE FORM (GET /metadata/offices/new)
    // ====================================================================

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long institutionId, Model model) {
        OfficeDTO officeDTO = new OfficeDTO();

        // If we came from a specific institution, pre-set it
        if (institutionId != null) {
            officeDTO.setInstitutionId(institutionId);
        } else {
            // Otherwise, fetch all institutions for the dropdown
            model.addAttribute("institutionList", institutionService.findAllInstitutions());
        }

        model.addAttribute("office", officeDTO);
        model.addAttribute("regionList", regionService.findAllRegions());
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/offices-form";
    }

    // ====================================================================
    // 3. HANDLE SAVE/UPDATE (POST /metadata/offices) 👈 NEW METHOD
    // ====================================================================

    @PostMapping
    public String saveOffice(
            @ModelAttribute("office") @Valid OfficeDTO officeDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        Long parentInstitutionId = officeDTO.getInstitutionId();

        // 1. Handle Validation Errors
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for Office DTO. Redirecting back to form.");

            // Re-add DTO and errors to flash for repopulation
            redirectAttributes.addFlashAttribute("office", officeDTO);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.office", bindingResult);

            // Determine redirect path (New or Edit)
            String redirectPath = (officeDTO.getOfficeId() == null) ?
                    "/metadata/offices/new?institutionId=" + parentInstitutionId :
                    "/metadata/offices/edit/" + officeDTO.getOfficeId();
            return "redirect:" + redirectPath;
        }

        // 2. Call Service to Save/Update
        try {
            OfficeDTO savedDTO;

            if (officeDTO.getOfficeId() == null) {
                // CREATE
                savedDTO = officeService.createOffice(officeDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Office created successfully!");
            } else {
                // UPDATE
                savedDTO = officeService.updateOffice(officeDTO.getOfficeId(), officeDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Office details updated successfully!");
            }

            // 3. Redirect back to the parent Institution's edit hub
            return "redirect:/metadata/institutions/edit/" + parentInstitutionId;

        } catch (ResourceNotFoundException e) {
            log.error("Save/Update failed due to missing parent Institution: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Parent institution not found.");

            // Redirect back to the creation form using the original parent ID
            return "redirect:/metadata/offices/new?institutionId=" + parentInstitutionId;
        } catch (Exception e) {
            // Catch other general service/DB errors
            log.error("General error during office save: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred: " + e.getMessage());

            // Redirect back to the relevant form
            String redirectPath = (officeDTO.getOfficeId() == null) ?
                    "/metadata/offices/new?institutionId=" + parentInstitutionId :
                    "/metadata/offices/edit/" + officeDTO.getOfficeId();
            return "redirect:" + redirectPath;
        }
    }


    // ====================================================================
    // 4. EDIT HUB (GET /metadata/offices/edit/{id})
    // ====================================================================

    @GetMapping("/edit/{officeId}")
    public String showEditForm(@PathVariable Long officeId, Model model) {
        if (!model.containsAttribute("office")) {
            try {
                OfficeDTO officeDTO = officeService.getOfficeById(officeId);
                model.addAttribute("office", officeDTO);

                // Fetch parent institution details for display context
                InstitutionDTO parentInstitution = institutionService.getInstitutionById(officeDTO.getInstitutionId());
                model.addAttribute("parentInstitution", parentInstitution);

                model.addAttribute("institution", parentInstitution);

                List<RegionDTO> regionList = regionService.findAllRegions();
                model.addAttribute("regionList", regionList);

            } catch (ResourceNotFoundException e) {
                log.error("Office not found with ID: {}", officeId);
                return "redirect:/metadata/offices";
            }
        }

        return "metadata/offices-form"; // Used for editing core details
    }
}