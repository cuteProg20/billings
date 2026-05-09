package com.samwel.srlis.finance.controller;

import com.samwel.srlis.finance.dto.OfferingDTO;
import com.samwel.srlis.finance.service.OfferingService;
import com.samwel.srlis.metadata.dto.DistrictDTO;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // Change from @RestController to @Controller
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller // Use @Controller for Thymeleaf views
@RequestMapping("/finance/offerings")
@RequiredArgsConstructor
@Slf4j
public class OfferingController {

    private final OfferingService offeringService;

    /**
     * Endpoint to list all Offerings.
     * Maps to the 'offering-list.html' template.
     */
    @GetMapping
    public String listOfferings(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. Keep your existing logic
        List<OfferingDTO> allOfferings = offeringService.findAllOfferings();


        // 2. Manual Pagination Calculations (so we don't change the Service)
        int totalItems = allOfferings.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int start = (page - 1) * size;
        int end = Math.min(start + size, totalItems);

        // Get the slice of data for the current page
        List<OfferingDTO> pageContent = (start < totalItems && start >= 0)
                ? allOfferings.subList(start, end)
                : new ArrayList<>();

        // 3. Add the specific attributes the Pagination HTML needs
        model.addAttribute("offerings", pageContent);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("pageSize", size);
        model.addAttribute("menuGroup", "SETTINGS");
        // 4. Modal DTO
        if (!model.containsAttribute("offeringDTO")) {
            model.addAttribute("offeringDTO", new OfferingDTO());
        }

        return "finance/offering-list";
    }

    // --- 2. SHOW NEW FORM (GET /finance/offerings/new) ---

    /**
     * Displays the form for creating a new Offering.
     * Maps to the 'offering-form.html' template.
     */
    @GetMapping("/new")
    public String showNewOfferingForm(Model model) {
        if (!model.containsAttribute("offeringDTO")) {
            model.addAttribute("offeringDTO", new OfferingDTO());
            model.addAttribute("menuGroup", "SETTINGS");        }
        return "finance/offering-form"; // Template name
    }

    // --- 4. HANDLE SAVE/UPDATE (POST /finance/offerings) ---

    /**
     * Handles form submission for both creation (ID null) and update (ID present).
     * The form POSTs back to the base path.
     */
    @PostMapping
    public String saveOrUpdateOffering(
            @ModelAttribute("offeringDTO") OfferingDTO offeringDTO,
            RedirectAttributes redirectAttributes) {

        // Note: You would typically use a BindingResult here to check for validation
        // errors
        // and return to the form if errors exist. Assuming validation passes for now.

        try {
            if (offeringDTO.getOfferingId() == null) {
                // Creation

                System.out.println(offeringDTO.getName());
                System.out.println(offeringDTO.getDescription());

                OfferingDTO savedDTO = offeringService.createOffering(offeringDTO);

                System.out.println(savedDTO.getName());
                System.out.println(savedDTO.getDescription());

                redirectAttributes.addFlashAttribute("successMessage", "Offering created successfully!");
                return "redirect:/finance/offerings";
            } else {
                // offeringService.(offeringDTO.getOfferingId(), offeringDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Offering updated successfully!");
                return "redirect:/finance/offerings" + offeringDTO.getOfferingId();
            }
        } catch (RuntimeException e) {
            // If service level failure (e.g., DB error, business rule), flash data back
            redirectAttributes.addFlashAttribute("offeringDTO", offeringDTO); // Repopulate form
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving offering: " + e.getMessage());

            // Redirect back to the correct form path (new or edit)
            if (offeringDTO.getOfferingId() == null) {
                return "redirect:/finance/offerings/new";
            } else {
                return "redirect:/finance/offerings/edit/" + offeringDTO.getOfferingId();
            }
        }
    }

    // --- 3. SHOW EDIT FORM (GET /finance/offerings/edit/{id}) ---

    /**
     * Displays the form for editing an existing Offering.
     * Maps to the 'offering-form.html' template.
     */
    @GetMapping("/edit/{offeringId}")
    public String showEditOfferingForm(@PathVariable Long offeringId, Model model) {
        try {
            // Check if the DTO was flashed back (e.g., failed validation redirect)
            if (!model.containsAttribute("offeringDTO")) {
                OfferingDTO offeringDTO = offeringService.getOfferingById(offeringId);
                model.addAttribute("offeringDTO", offeringDTO);
                model.addAttribute("menuGroup", "SETTINGS");            }
        } catch (ResourceNotFoundException e) {
            // If the offering isn't found, redirect to the list with an error message
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/finance/offerings";
        }
        return "finance/offering-form"; // Template name
    }
}