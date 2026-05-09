package com.samwel.srlis.metadata.controller;


import com.samwel.srlis.metadata.dto.CouncilDTO;
import com.samwel.srlis.metadata.dto.DistrictDTO;
import com.samwel.srlis.metadata.dto.RegionDTO;
import com.samwel.srlis.metadata.service.CouncilService;
import com.samwel.srlis.metadata.service.DistrictService;
import com.samwel.srlis.metadata.service.RegionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/metadata/districts")
@RequiredArgsConstructor
@Slf4j
public class DistrictController {

    private final DistrictService districtService;
    private final RegionService regionService;
    private final CouncilService councilService;

    // --- CREATE/LIST (Simplified for hierarchy linkage) ---

    // Display list (often filtered by regionId)
    @GetMapping
    public String listDistricts(
            Model model,
            @RequestParam(name = "regionId", required = false) Long regionId,
            @RequestParam(name = "pageNo", defaultValue = "1") int pageNo,      // ← was "page"
            @RequestParam(name = "pageSize", defaultValue = "10") int pageSize, // ← was "size"
            @RequestParam(name = "sortField", defaultValue = "name") String sortField,
            @RequestParam(name = "sortDir", defaultValue = "asc") String sortDir,
            @RequestParam(name = "search", required = false) String search) {   // ← add search

        Page<DistrictDTO> districtPage;
        String title;

        if (regionId == null) {
            districtPage = districtService.findPaginated(pageNo, pageSize, sortField, sortDir, search);
            title = "All Defined Districts";
        } else {
            districtPage = districtService.findPaginatedByRegion(regionId, pageNo, pageSize, sortField, sortDir, search);
            title = "Filtered Districts";
        }

        model.addAttribute("districts", districtPage.getContent());
        model.addAttribute("currentPage", pageNo);          // ← was pageNo + 1 (wrong)
        model.addAttribute("totalPages", districtPage.getTotalPages());
        model.addAttribute("totalItems", districtPage.getTotalElements());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("searchTerm", search);           // ← so template can echo it back
        model.addAttribute("parentRegionId", regionId);
        model.addAttribute("pageTitle", title);
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/districts-list";
    }

    @PostMapping
    public String saveDistrict(@ModelAttribute("district") DistrictDTO districtDTO, RedirectAttributes redirectAttributes) {
        try {
            districtService.createDistrict(districtDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Region created successfully.");
        } catch (Exception e) {
            log.error("District creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/metadata/regions/new";
        }
        return "redirect:/metadata/regions";
    }

    // --- EDIT HUB ---
    @GetMapping("/edit/{districtId}")
    public String showEditForm(@PathVariable("districtId") Long districtId, Model model) {
        DistrictDTO districtDTO = districtService.getDistrictById(districtId);
        model.addAttribute("district", districtDTO);

        List<CouncilDTO> councils = councilService.getCouncilsByDistrictId(districtId);
        model.addAttribute("councils", councils);
        model.addAttribute("menuGroup", "SETTINGS");
        return "/metadata/districts-form";
    }

    // --- CHILD CREATION REDIRECT (Link: Add Council) ---
    @GetMapping("/{id}/add-council")
    public String redirectToCreateCouncil(@PathVariable Integer id) {
        return "redirect:/metadata/councils/new?districtId=" + id;
    }
}