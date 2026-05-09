// WardController.java
package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.metadata.dto.CouncilDTO;
import com.samwel.srlis.metadata.dto.StreetDTO;
import com.samwel.srlis.metadata.dto.WardDTO;
import com.samwel.srlis.metadata.entity.Ward;
import com.samwel.srlis.metadata.service.CouncilService;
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
    @RequestMapping("/metadata/wards")
@RequiredArgsConstructor
public class WardController {

    private final WardService wardService;
    private final CouncilService councilService;
    private final StreetService streetService;

    @GetMapping
    public String listWards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            Model model) {

        log.info("Fetching wards - page: {}, size: {}, search: {}", page, size, search);

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<WardDTO> wardPage = (search != null && !search.isBlank())
                ? wardService.searchWards(search.trim(), pageable)
                : wardService.getAllWards(pageable);

        model.addAttribute("wards", wardPage);
        model.addAttribute("currentPage", wardPage.getNumber());
        model.addAttribute("totalPages", wardPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("menuGroup", "SETTINGS");
        log.debug("Returning {} wards for display", wardPage.getTotalElements());
        return "metadata/ward-list";
    }

    @GetMapping({"/new", "/new/{councilId}"})
    public String createWardForm(Model model, @PathVariable(required = false) Long councilId) {
        WardDTO wardDTO = new WardDTO();

        if (councilId != null) {
            // Mode A: Contextual - Creating from a specific Council
            CouncilDTO parentCouncil = councilService.getCouncilById(councilId);
            model.addAttribute("parentCouncil", parentCouncil);
        } else {
            // Mode B: Global - User must pick a Council (Optional: add list of Councils to model)
            model.addAttribute("councilList", councilService.getAllCouncils());
        }

        model.addAttribute("ward", wardDTO);
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/ward-form";
    }

    @PostMapping
    public String saveWard(@Valid @ModelAttribute("ward") WardDTO wardDTO,
                           BindingResult result,
                           RedirectAttributes ra,
                           Model model) {
        log.info("Saving ward: {}", wardDTO.getName());
        model.addAttribute("menuGroup", "SETTINGS");
        if (result.hasErrors()) {
            log.warn("Ward validation failed: {}", result.getAllErrors());
            model.addAttribute("ward", wardDTO);
            return "metadata/ward-form";
        }

        try {
            wardService.createWard(wardDTO);
            log.info("Ward created successfully: {}", wardDTO.getName());
            ra.addFlashAttribute("success", "Ward created successfully!");
        } catch (Exception e) {
            log.error("Failed to create ward: {}", wardDTO.getName(), e);
            ra.addFlashAttribute("error", "Failed to create ward. Please try again.");
        }
        return "redirect:/metadata/wards";
    }

    @GetMapping("/edit/{wardId}")
    public String editWard(@PathVariable Long wardId, Model model) {
        log.info("Opening edit form for ward ID: {}", wardId);
        WardDTO ward = wardService.getWardById(wardId);
        model.addAttribute("ward", ward);
        model.addAttribute("menuGroup", "SETTINGS");
        try {
            // You MUST have a service method like this to fetch children by parent FK
            List<StreetDTO> streets = streetService.getStreetsByWardId(wardId);
            model.addAttribute("streets", streets);
            // log.info("Successfully loaded {} streets for Ward ID: {}", streets.size(), wardId);
        } catch (Exception e) {
            // Handle case where service fails, pass empty list gracefully
            model.addAttribute("streets", List.of());
            // log.error("Error fetching streets for Ward ID: {}", wardId, e);
        }

        return "metadata/ward-form";
    }

    @PostMapping("/edit/{wardId}")
    public String updateWard(@PathVariable Long wardId,
                             @Valid @ModelAttribute("ward") WardDTO wardDTO,
                             BindingResult result,
                             RedirectAttributes ra,
                             Model model) {
        log.info("Updating ward ID: {} → {}", wardId, wardDTO.getName());
        model.addAttribute("menuGroup", "SETTINGS");
        if (result.hasErrors()) {
            log.warn("Update validation failed for ward ID {}: {}", wardId, result.getAllErrors());
            model.addAttribute("ward", wardDTO);
            return "metadata/ward-form";
        }

        try {
            wardService.updateWard(wardId, wardDTO);
            log.info("Ward ID {} updated successfully", wardId);
            ra.addFlashAttribute("success", "Ward updated successfully!");
        } catch (Exception e) {
            log.error("Failed to update ward ID: {}", wardId, e);
            ra.addFlashAttribute("error", "Failed to update ward.");
        }
        return "redirect:/metadata/wards";
    }

    @PostMapping("/delete/{id}")
    public String deleteWard(@PathVariable Long id, RedirectAttributes ra) {
        log.info("Deleting ward ID: {}", id);
        try {
            wardService.deleteWard(id);
            log.info("Ward ID {} deleted successfully", id);
            ra.addFlashAttribute("success", "Ward deleted successfully!");
        } catch (Exception e) {
            log.error("Failed to delete ward ID: {}", id, e);
            ra.addFlashAttribute("error", "Cannot delete ward — it may be in use.");
        }
        return "redirect:/metadata/wards";
    }

    @GetMapping("/by-council/{councilId}")
    public String wardsByCouncil(@PathVariable Long councilId, Model model) {
        log.info("Fetching wards for council ID: {}", councilId);
        List<WardDTO> wards = wardService.getWardsByCouncilId(councilId);
        model.addAttribute("wards", wards);
        model.addAttribute("councilId", councilId);
        model.addAttribute("menuGroup", "SETTINGS");
        log.debug("Found {} wards for council {}", wards.size(), councilId);
        return "metadata/ward-list-by-council";
    }
}