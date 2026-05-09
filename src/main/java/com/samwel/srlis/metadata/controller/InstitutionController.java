package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.metadata.dto.*;
import com.samwel.srlis.metadata.service.*;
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
@RequestMapping("/metadata/institutions")
@RequiredArgsConstructor
@Slf4j
public class InstitutionController {

    private final InstitutionService institutionService;
    private final CouncilService councilService;
    private final OfficeService officeService;
    private final RegionService regionService;
    private final DistrictService districtService;

    // =========================================================================
    // LIST
    // =========================================================================

    @GetMapping
    public String listInstitutions(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Long councilId
    ) {
        Page<InstitutionDTO> institutionPage =
                institutionService.findPaginated(page - 1, size, sortField, sortDir, keyword, councilId);

        model.addAttribute("institutions", institutionPage.getContent());

        model.addAttribute("institutionPage", institutionPage);

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", institutionPage.getTotalPages());
        model.addAttribute("totalItems", institutionPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("parentCouncilId", councilId);
        model.addAttribute("menuGroup", "SETTINGS");
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");

        return "metadata/institutions-list";
    }

    // =========================================================================
    // CREATE (GET)
    // =========================================================================

    @GetMapping("/new")
    public String showCreateForm(Model model,
                                 @RequestParam(required = false) Long councilId) {

        InstitutionDTO dto;

        if (model.containsAttribute("institution")) {
            dto = (InstitutionDTO) model.getAttribute("institution");
        } else {
            dto = new InstitutionDTO();
            dto.setCouncilId(councilId);
        }

        model.addAttribute("institution", dto);

        // Always load regions
        model.addAttribute("regionList", regionService.findAllRegions());
        model.addAttribute("menuGroup", "SETTINGS");
        // District and council are loaded dynamically by JS — keep empty
        model.addAttribute("districtList", List.of());
        model.addAttribute("councilList", List.of());

        return "metadata/institutions-form";
    }

    // =========================================================================
    // CREATE / UPDATE (POST)
    // =========================================================================

    @PostMapping
    public String saveInstitution(
            @Valid @ModelAttribute("institution") InstitutionDTO dto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("institution", dto);
            redirectAttributes.addFlashAttribute(
                    "org.springframework.validation.BindingResult.institution", result);

            if (dto.getInstitutionId() == null) {
                return "redirect:/metadata/institutions/new";
            }
            return "redirect:/metadata/institutions/edit/" + dto.getInstitutionId();
        }

        try {
            InstitutionDTO saved;

            if (dto.getInstitutionId() == null) {
                saved = institutionService.createInstitution(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Institution created successfully.");
            } else {
                saved = institutionService.updateInstitution(dto.getInstitutionId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Institution updated successfully.");
            }

            return "redirect:/metadata/institutions/edit/" + saved.getInstitutionId();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unexpected error: " + e.getMessage());
            return "redirect:/metadata/institutions/new";
        }
    }

    // =========================================================================
    // EDIT (GET)
    // =========================================================================

    @GetMapping("/edit/{institutionId}")
    public String showEditForm(@PathVariable Long institutionId, Model model) {

        InstitutionDTO dto;

        if (model.containsAttribute("institution")) {
            dto = (InstitutionDTO) model.getAttribute("institution");
        } else {
            dto = institutionService.getInstitutionById(institutionId);
            model.addAttribute("institution", dto);
        }

        // Regions always needed
        model.addAttribute("regionList", regionService.findAllRegions());
        model.addAttribute("menuGroup", "SETTINGS");
        // Preload hierarchy so JS auto-selects
        Long districtId = dto.getDistrictId();
        Long regionId = dto.getRegionId();

        if (regionId != null) {
            model.addAttribute("districtList", districtService.getDistrictsByRegionId(regionId));
        } else {
            model.addAttribute("districtList", List.of());
        }

        if (districtId != null) {
            model.addAttribute("councilList", councilService.getCouncilsByDistrictId(districtId));
        } else {
            model.addAttribute("councilList", List.of());
        }

        // Offices for display under institution
        List<OfficeDTO> offices = officeService.getOfficesByInstitutionId(institutionId);
        model.addAttribute("offices", offices);

        return "metadata/institutions-form";
    }

    @GetMapping("/districts/by-region/{regionId}")
    @ResponseBody
    public List<DistrictDTO> getDistricts(@PathVariable Long regionId) {
        return districtService.getDistrictsByRegionId(regionId);
    }

    @GetMapping("/councils/by-district/{districtId}")
    @ResponseBody
    public List<CouncilDTO> getCouncils(@PathVariable Long districtId) {
        return councilService.getCouncilsByDistrictId(districtId);
    }

}
