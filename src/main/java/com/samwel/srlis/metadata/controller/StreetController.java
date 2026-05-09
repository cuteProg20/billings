// StreetController.java
package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.metadata.dto.StreetDTO;
import com.samwel.srlis.metadata.dto.WardDTO;
import com.samwel.srlis.metadata.service.StreetService;
import com.samwel.srlis.metadata.service.WardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;


@Slf4j
@Controller
@RequestMapping("/metadata/streets")
@RequiredArgsConstructor
public class StreetController {

    private final StreetService streetService;
    private final WardService wardService;

    @GetMapping
    public String listStreets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            Model model) {

        log.info("Fetching streets - page: {}, size: {}, search: {}", page, size, search);

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<StreetDTO> streetPage = (search != null && !search.isBlank())
                ? streetService.searchStreets(search.trim(), pageable)
                : streetService.getAllStreets(pageable);

        model.addAttribute("streets", streetPage);
        model.addAttribute("currentPage", streetPage.getNumber());
        model.addAttribute("totalPages", streetPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("menuGroup", "SETTINGS");
        log.debug("Returning {} streets", streetPage.getTotalElements());
        return "metadata/street-list";
    }

    @GetMapping({"/new", "/new/{wardId}"})
    public String createStreetForm(@PathVariable(required = false) Long wardId, Model model) {
        StreetDTO streetDTO = new StreetDTO();

        if (wardId != null) {
            // Mode A: Contextual (From a specific Ward)
            WardDTO parentWard = wardService.getWardById(wardId);
            streetDTO.setWardId(wardId);
            streetDTO.setWardName(parentWard.getName());
            streetDTO.setCouncilName(parentWard.getCouncilName());
            streetDTO.setRegionName(parentWard.getRegionName());
            model.addAttribute("parentWard", parentWard);
        } else {
            // Mode B: Global (Select Ward from dropdown)
            model.addAttribute("wardList", wardService.getAllWardsList());
        }

        model.addAttribute("street", streetDTO);
        return "metadata/street-form";
    }

    @PostMapping
    public String saveStreet(@Valid @ModelAttribute("street") StreetDTO streetDTO,
                             BindingResult result,
                             RedirectAttributes ra,
                             Model model) {
        log.info("Saving street: {} (Ward ID: {})", streetDTO.getName(), streetDTO.getWardId());

        if (result.hasErrors()) {
            log.warn("Street validation failed: {}", result.getAllErrors());
            model.addAttribute("wards", wardService.getAllWardsList());
            return "metadata/street-form";
        }

        try {
            streetService.createStreet(streetDTO);
            log.info("Street created successfully: {}", streetDTO.getName());
            ra.addFlashAttribute("success", "Street created successfully!");
        } catch (Exception e) {
            log.error("Failed to create street: {}", streetDTO.getName(), e);
            ra.addFlashAttribute("error", "Failed to create street.");
        }
        return "redirect:/metadata/streets";
    }

    @GetMapping("/edit/{streetId}")
    public String editStreet(@PathVariable Long streetId, Model model) {
        log.info("Opening edit form for street ID: {}", streetId);
        model.addAttribute("street", streetService.getStreetByStreetId(streetId));
        model.addAttribute("wards", wardService.getAllWardsList());
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/street-form";
    }

    @PostMapping("edit/{streetId}")
    public String updateStreet(@PathVariable Long streetId,
                               @Valid @ModelAttribute("street") StreetDTO streetDTO,
                               BindingResult result,
                               RedirectAttributes ra,
                               Model model) {
        log.info("Updating street ID: {} → {}", streetId, streetDTO.getName());

        if (result.hasErrors()) {
            log.warn("Update validation failed: {}", result.getAllErrors());
            model.addAttribute("wards", wardService.getAllWardsList());
            return "metadata/street-form";
        }

        try {
            streetService.updateStreet(streetId, streetDTO);
            log.info("Street ID {} updated successfully", streetId);
            ra.addFlashAttribute("success", "Street updated successfully!");
        } catch (Exception e) {
            log.error("Failed to update street ID: {}", streetId, e);
            ra.addFlashAttribute("error", "Failed to update street.");
        }
        return "redirect:/metadata/streets";
    }

    @PostMapping("/delete/{id}")
    public String deleteStreet(@PathVariable Long id, RedirectAttributes ra) {
        log.info("Deleting street ID: {}", id);
        try {
            streetService.deleteStreet(id);
            log.info("Street ID {} deleted successfully", id);
            ra.addFlashAttribute("success", "Street deleted successfully!");
        } catch (Exception e) {
            log.error("Failed to delete street ID: {}", id, e);
            ra.addFlashAttribute("error", "Cannot delete street — it may be in use.");
        }
        return "redirect:/metadata/streets";
    }

    @GetMapping("/by-ward/{wardId}")
    public String streetsByWard(@PathVariable Long wardId, Model model) {
        log.info("Fetching streets for ward ID: {}", wardId);
        List<StreetDTO> streets = streetService.getStreetsByWardId(wardId);
        model.addAttribute("streets", streets);
        model.addAttribute("wardId", wardId);
        log.debug("Found {} streets in ward {}", streets.size(), wardId);
        return "metadata/street-list";
    }
}