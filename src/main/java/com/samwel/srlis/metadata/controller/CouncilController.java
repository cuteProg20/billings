package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.metadata.dto.CouncilDTO;
import com.samwel.srlis.metadata.dto.DistrictDTO; // Needed for parent context
import com.samwel.srlis.metadata.dto.InstitutionDTO; // Needed for child list
import com.samwel.srlis.metadata.dto.WardDTO;
import com.samwel.srlis.metadata.service.CouncilService;
import com.samwel.srlis.metadata.service.DistrictService; // To fetch parent District details
import com.samwel.srlis.metadata.service.InstitutionService; // To fetch child list
import com.samwel.srlis.metadata.service.WardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/metadata/councils")
@RequiredArgsConstructor
@Slf4j
public class CouncilController {

    private final CouncilService councilService;
    private final DistrictService districtService;
    private final InstitutionService institutionService;
    private final WardService wardService;

    // ====================================================================
    // 1. LIST & SEARCH (GET /admin/councils)
    // ====================================================================

    @GetMapping
    public String listCouncils(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Long districtId
    ) {

        Page<CouncilDTO> councilPage = councilService.findPaginated(
                page - 1, size, sortField, sortDir, keyword, districtId);

        model.addAttribute("councilPage", councilPage);

        model.addAttribute("councils", councilPage.getContent());

        model.addAttribute("parentDistrictId", districtId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageSize", size);
        model.addAttribute("menuGroup", "SETTINGS");
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");

        return "metadata/councils-list";
    }

    // ====================================================================
    // 2. CREATE FORM (GET /admin/councils/new)
    // ====================================================================

    @GetMapping({"/new", "/new/{districtId}"})
    public String showCreateForm(@PathVariable(required = false) Long districtId, Model model) {
        CouncilDTO councilDTO = new CouncilDTO();

        if (districtId != null) {
            // Mode A: Contextual - Creating from a specific District
            DistrictDTO parentDistrict = districtService.getDistrictById(districtId);
            model.addAttribute("parentDistrict", parentDistrict);
            councilDTO.setDistrictId(districtId);
        } else {
            // Mode B: Global - Selecting District from dropdown
            model.addAttribute("districtList", districtService.getAllDistricts());
        }
        model.addAttribute("menuGroup", "SETTINGS");
        model.addAttribute("council", councilDTO);
        return "metadata/councils-form";
    }

    // ====================================================================
    // 3. CREATE (POST /admin/councils)
    // ====================================================================

    @PostMapping
    public String saveCouncil(
            @ModelAttribute("council") CouncilDTO councilDTO,
            RedirectAttributes redirectAttributes) {

        Long parentDistrictId = councilDTO.getDistrictId();

        if (parentDistrictId == null) {
            log.error("Form submission error: Parent District ID is missing.");
            redirectAttributes.addFlashAttribute("errorMessage", "Parent district context was lost.");
            return "redirect:/metadata/districts";
        }

        // This method handles creation (councilId == null) or update (councilId !=
        // null)
        if (councilDTO.getCouncilId() == null) {
            try {
                log.info("Handling POST for new council in District ID: {}", parentDistrictId);
                // Service call to create the council
                CouncilDTO savedCouncil = councilService.createCouncil(councilDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Council created successfully!");
                // Redirect to the edit view of the newly created council
                return "redirect:/metadata/councils";
            } catch (RuntimeException e) {
                // If creation fails (e.g., validation error, DB constraint)
                log.error("Council creation failed for District ID {}: {}", parentDistrictId, e.getMessage());
                redirectAttributes.addFlashAttribute("council", councilDTO);
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
                // Redirect back to the form
                return "redirect:/metadata/councils/new/" + parentDistrictId;
            }
        }

        // --- Handle Update/Edit submission (if it somehow hit this endpoint instead of
        // /edit/{id}) ---
        else {
            log.warn("POST /metadata/councils called for existing council ID: {}. Assuming redirect or error.",
                    councilDTO.getCouncilId());
            // This branch typically wouldn't execute if the form action for updates is
            // correct:
            // form action for update: '/metadata/councils/edit/' + ${council.councilId}
            // Since the action is different for updates, this only executes if the update
            // URL
            // accidentally hits this mapping. Let's redirect it to its correct edit page.
            return "redirect:/metadata/councils/edit/" + councilDTO.getCouncilId();
        }
    }

    // ====================================================================
    // 3. EDIT HUB (GET /admin/councils/edit/{id})
    // ====================================================================


    // Import List and Autowire WardService at the class level

    @GetMapping("/edit/{councilId}")
    public String showEditForm(
            @PathVariable Long councilId,
            Model model,
            RedirectAttributes redirectAttributes) {

        CouncilDTO councilDTO = null;

        // 1. Check for Flashed Data (After failed POST)
        if (model.containsAttribute("council")) {
            councilDTO = (CouncilDTO) model.getAttribute("council");
            log.info("Loaded Council DTO from flash attributes for ID: {}", councilId);
        }

        // 2. Initial Load from Database (If DTO is NOT in flash memory)
        if (councilDTO == null) {
            try {
                councilDTO = councilService.getCouncilById(councilId);
                log.info("Successfully fetched Council DTO from DB for ID: {}", councilId);
            } catch (ResourceNotFoundException e) {
                log.warn("Attempt to edit non-existent Council ID: {}", councilId);
                redirectAttributes.addFlashAttribute("errorMessage", "Council not found.");
                return "redirect:/metadata/councils";
            }
        }

        // 3. Fetch Parent/Child Data (Using data from the guaranteed DTO)
        Long parentDistrictId = councilDTO.getDistrictId();

        if (parentDistrictId != null) {
            try {
                DistrictDTO parentDistrict = districtService.getDistrictById(parentDistrictId);
                model.addAttribute("parentDistrict", parentDistrict);
            } catch (ResourceNotFoundException e) {
                log.error("Parent District ID {} not found for Council {}. FK is orphaned.", parentDistrictId, councilId);
                model.addAttribute("parentDistrict", null);
                model.addAttribute("errorMessage", "Warning: Parent district data is missing.");
            }
        }

        // Fetch associated institutions (Children of this Council)
        List<InstitutionDTO> institutions = institutionService.getInstitutionsByCouncilId(councilId);
        model.addAttribute("institutions", institutions);
        model.addAttribute("menuGroup", "SETTINGS");
        // ************************************************
        // NEW LOGIC: FETCH AND ADD WARDS
        // ************************************************
        try {
            List<WardDTO> wards = wardService.getWardsByCouncilId(councilId);
            model.addAttribute("wards", wards);
            log.info("Successfully fetched {} wards for Council ID: {}", wards.size(), councilId);
        } catch (Exception e) {
            log.error("Error fetching wards for Council ID: {}", councilId, e);
            model.addAttribute("wards", List.of()); // Ensure an empty list is passed on error
        }
        // ************************************************

        // 4. Attach the DTO to the model (for th:object binding)
        model.addAttribute("council", councilDTO);

        return "metadata/councils-form";
    }
    /**
     * Redirects to the Institution creation form, carrying the parent Council ID.
     * URL: /admin/institutions/new?councilId={id}
     */
    @GetMapping("/{id}/add-institution")
    public String redirectToCreateInstitution(@PathVariable Integer id) {
        return "redirect:/metadata/institutions/new?councilId=" + id;
    }
}