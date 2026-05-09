package com.samwel.srlis.actor.controller;

import com.samwel.srlis.actor.dto.FirmDTO;
import com.samwel.srlis.actor.mapper.FirmMapper;
import com.samwel.srlis.actor.service.FirmService;
import com.samwel.srlis.metadata.service.RegionService;
import com.samwel.srlis.metadata.service.StreetService;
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
@RequestMapping("/actors/firms")
@RequiredArgsConstructor
public class FirmController {

    private final FirmService firmService;
    private final StreetService streetService;
    private final RegionService regionService;

    /**
     * Displays a paginated list of firms, optionally filtered by a free‑text search.
     * <p>
     * Delegates to {@link FirmService#searchFirms(String, org.springframework.data.domain.Pageable)} for
     * data retrieval and exposes pagination metadata and the current search term to the view model.
     *
     * @param page   zero‑based page index
     * @param size   number of items per page
     * @param search optional search term applied to firm fields
     * @param model  Spring MVC view model
     * @return name of the list view template
     */
    // ========================
    // LIST + SEARCH + PAGINATION
    // ========================
    @GetMapping
    public String listFirms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        // Log the navigation context (page, size, search term) for traceability
        log.info("Accessing firms list - page: {}, size: {}, search: {}", page, size, search);

        // Build a pageable request that always sorts firms by name in ascending order
        Pageable pageable = PageRequest.of(page, size, Sort.by("firmName").ascending());
        Page<FirmDTO> firmPage;

        if (search != null && !search.trim().isEmpty()) {
            // Run a filtered search when a non‑blank search term is provided
            firmPage = firmService.searchFirms(search.trim(), pageable);
            model.addAttribute("search", search);
            log.info("Search performed for: {} → {} results", search, firmPage.getTotalElements());
        } else {
            // Fall back to retrieving all firms when no search term is supplied
            firmPage = firmService.searchFirms("", pageable);
        }

        // Expose page data and summary information to the view template
        model.addAttribute("firms", firmPage);
        model.addAttribute("currentPage", firmPage.getNumber());
        model.addAttribute("totalPages", firmPage.getTotalPages());
        model.addAttribute("totalItems", firmPage.getTotalElements());
        model.addAttribute("menuGroup", "REGISTRATION");
        return "actor/firm-list"; // → templates/actor/firm/firm-list.html
    }

    /**
     * Opens the form for registering a new firm.
     * <p>
     * Initializes an empty {@link FirmDTO}, loads reference data such as regions, and sets common
     * view attributes required by the firm form template.
     *
     * @param model Spring MVC view model
     * @return name of the firm form view template
     */
    // ========================
    // CREATE NEW FIRM
    // ========================
    @GetMapping("/new")
    public String createFirmForm(Model model) {
        log.info("Opening new firm form");

        // Prepare an empty DTO instance that backs the creation form
        model.addAttribute("firm", new FirmDTO());
        model.addAttribute("menuGroup", "REGISTRATION");
        // Load the top‑level reference data (regions) required by the address section of the form
        try {
            model.addAttribute("regionList", regionService.findAllRegions());
        } catch (Exception e) {
            log.error("Failed to load regions for the firm form.", e);
            // Provide an empty list so the view can still render gracefully
            model.addAttribute("regionList", List.of());
        }

        // The previous streets list is removed since it's loaded dynamically now.
        // model.addAttribute("streets", streetService.getStreets()); // REMOVED

        model.addAttribute("pageTitle", "Register New Firm");
        return "actor/firm-form";
    }

    /**
     * Handles submission of the firm form for both create and update operations.
     * <p>
     * When validation fails, the same form view is redisplayed with validation errors.
     * On success, the method delegates to the service layer to create or update the firm and
     * redirects back to the firms list with an appropriate flash message.
     *
     * @param firmDTO the form‑backing bean representing the firm
     * @param result  binding/validation result for the form
     * @param ra      redirect attributes used to store flash messages
     * @param model   Spring MVC view model
     * @return redirect to the firms list or the firm form view in case of validation errors
     */
    @PostMapping
    public String saveFirm(
            @Valid @ModelAttribute("firm") FirmDTO firmDTO,
            BindingResult result,
            RedirectAttributes ra,
            Model model) {

        // Log the high‑level intent (create vs update is decided later based on the ID)
        log.info("Saving firm: {}", firmDTO.getFirmName());
        model.addAttribute("menuGroup", "REGISTRATION");
        if (result.hasErrors()) {
            // Short‑circuit back to the form if bean validation reports any errors
            log.warn("Firm validation failed: {}", result.getAllErrors());
            // Preserve a meaningful page title depending on whether this is a new or existing firm
            model.addAttribute("pageTitle", firmDTO.getFirmId() == null ? "Register New Firm" : "Edit Firm");
            return "actor/firm-form";
        }

        try {
            if (firmDTO.getFirmId() == null) {
                // No ID present → treat this as a new firm registration
                firmService.createFirm(firmDTO);
                // Use a flash attribute so the success message survives the redirect
                ra.addFlashAttribute("success", "Firm registered successfully!");
                log.info("New firm created: {}", firmDTO.getFirmName());
            } else {
                // Existing ID present → perform an update
                firmService.updateFirm(firmDTO.getFirmId(), firmDTO);
                ra.addFlashAttribute("success", "Firm updated successfully!");
                log.info("Firm updated: ID={} → {}", firmDTO.getFirmId(), firmDTO.getFirmName());
            }
        } catch (Exception e) {
            // Catch any unexpected persistence or business exceptions and communicate a generic error
            log.error("Failed to save firm: {}", firmDTO.getFirmName(), e);
            ra.addFlashAttribute("error", "Failed to save firm. Please try again.");
        }

        return "redirect:/actors/firms";
    }

    /**
     * Opens the edit form for an existing firm.
     * <p>
     * Loads the firm by its identifier and pre‑populates the form with its current data.
     *
     * @param firmId identifier of the firm to edit
     * @param model  Spring MVC view model
     * @return name of the firm form view template
     */
    // ========================
    // EDIT FIRM
    // ========================
    @GetMapping("/edit/{firmId}")
    public String editFirm(@PathVariable Long firmId, Model model) {
        // Log which firm is being opened for editing
        log.info("Opening edit form for firm ID: {}", firmId);
        // Retrieve the current state of the firm to pre‑populate the form fields
        FirmDTO firm = firmService.getFirmById(firmId);
        model.addAttribute("firm", firm);
        model.addAttribute("pageTitle", "Edit Firm: " + firm.getFirmName());
        model.addAttribute("menuGroup", "REGISTRATION");

        return "actor/firm-form";
    }

    /**
     * Deletes an existing firm.
     * <p>
     * Delegates deletion to the service layer and uses flash messages to communicate success
     * or failure (e.g. when the firm is referenced by other records) before redirecting to
     * the firms list.
     *
     * @param firmId identifier of the firm to delete
     * @param ra     redirect attributes used to store flash messages
     * @return redirect to the firms list view
     */
    // ========================
    // DELETE FIRM
    // ========================
    @PostMapping("/delete/{firmId}")
    public String deleteFirm(@PathVariable Long firmId, RedirectAttributes ra) {
        // Log the deletion attempt for auditing and troubleshooting
        log.info("Deleting firm ID: {}", firmId);
        try {
            // Delegate the actual deletion to the service layer
            firmService.deleteFirm(firmId);
            // Signal success to the user after redirect
            ra.addFlashAttribute("success", "Firm deleted successfully!");
            log.info("Firm deleted: ID={}", firmId);
        } catch (Exception e) {
            // Handle common failure scenarios (e.g. foreign‑key constraints) with a user‑friendly message
            log.error("Failed to delete firm ID: {}", firmId, e);
            ra.addFlashAttribute("error", "Cannot delete firm — it may have associated records.");
        }
        return "redirect:actor/firm-list";
    }
}