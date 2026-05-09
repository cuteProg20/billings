package com.samwel.srlis.actor.controller;

import com.samwel.srlis.actor.dto.ResourceDTO;
import com.samwel.srlis.actor.service.ResourceService;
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
@RequestMapping("/actors/resources")
@RequiredArgsConstructor
@Slf4j
public class ResourceController {

    private final ResourceService resourceService;

    // ====================================================================
    // 1. LIST & SEARCH (GET /admin/resources)
    // ====================================================================

    @GetMapping
    public String listResources(
            Model model,
            @PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("Request received for Resource list. Search: {}", search);
        Page<ResourceDTO> resourcePage = resourceService.findPaginated(search, pageable);

        model.addAttribute("resourcePage", resourcePage);
        model.addAttribute("resources", resourcePage.getContent());
        model.addAttribute("searchTerm", search != null ? search : "");
        model.addAttribute("page", resourcePage);

        return "actor/resources-list"; // Template: list.html
    }

    // ====================================================================
    // 2. SHOW CREATE FORM (GET /admin/resources/new)
    // ====================================================================

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("resource")) {
            model.addAttribute("resource", new ResourceDTO());
        }
        return "actor/resources-form"; // Template: form.html
    }

    // ====================================================================
    // 3. HANDLE CREATE/UPDATE (POST /admin/resources)
    // ====================================================================

    @PostMapping
    public String saveResource(@ModelAttribute("resource") ResourceDTO resourceDTO, RedirectAttributes redirectAttributes) {
        String action = resourceDTO.getResourceId() == null ? "created" : "updated";
        log.info("Handling {} resource: {}", action, resourceDTO.getName());

        try {
            if (resourceDTO.getResourceId() == null) {
                resourceService.createResource(resourceDTO);
            } else {
                resourceService.updateResource(resourceDTO.getResourceId(), resourceDTO);
            }
            redirectAttributes.addFlashAttribute("successMessage", "Resource " + action + " successfully.");
            return "redirect:/admin/resources";

        } catch (RuntimeException e) {
            log.error("Resource {} failed: {}", action, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

            // Re-add DTO to preserve input and redirect back to the correct form
            redirectAttributes.addFlashAttribute("resource", resourceDTO);

            if (resourceDTO.getResourceId() == null) {
                return "redirect:/admin/resources/new";
            } else {
                return "redirect:/admin/resources/edit/" + resourceDTO.getResourceId();
            }
        }
    }

    // ====================================================================
    // 4. SHOW EDIT FORM (GET /admin/resources/edit/{id})
    // ====================================================================

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("resource")) {
            try {
                ResourceDTO resourceDTO = resourceService.getResourceById(id);
                model.addAttribute("resource", resourceDTO);
            } catch (ResourceNotFoundException e) {
                log.warn("Attempted to edit non-existent resource ID: {}", id);
                return "redirect:/admin/resources";
            }
        }
        return "actor/resources-form";
    }

    // ====================================================================
    // 5. DELETE (POST /admin/resources/delete/{id})
    // ====================================================================

    @PostMapping("/delete/{id}")
    public String deleteResource(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            resourceService.deleteResource(id);
            redirectAttributes.addFlashAttribute("successMessage", "Resource deleted successfully.");
        } catch (RuntimeException e) {
            log.error("Deletion failed for resource ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/resources";
    }
}