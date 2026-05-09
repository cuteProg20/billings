package com.samwel.srlis.workflow.controller;

import com.samwel.srlis.actor.service.RoleService;
import com.samwel.srlis.workflow.dto.ServiceDTO;
import com.samwel.srlis.workflow.mapper.ServiceMapper;
import com.samwel.srlis.workflow.service.ServiceRoleService;
import com.samwel.srlis.workflow.service.ServiceCatalogueService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
// Assuming these services are available for dropdown data:
import com.samwel.srlis.finance.service.FeeStructureService;
import com.samwel.srlis.metadata.service.CatalogueService;
import com.samwel.srlis.workflow.service.ProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/workflows/services")
@RequiredArgsConstructor
@Slf4j
public class ServiceController {

    private final ServiceCatalogueService serviceCatalogueService;
    // Assume dependencies for dropdown data loading
    private final FeeStructureService feeStructureService;
    private final CatalogueService catalogueService;
    private final ProcessService processService;
    private final RoleService roleService;
    private final ServiceRoleService serviceRoleService;
    private final ServiceMapper serviceMapper;

    // ----------------------------------------------------------------------
    // 1. READ (List View)
    // ----------------------------------------------------------------------
    @GetMapping
    public String listServices(
            Model model,
            @PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for service list. Search: {}", search);
        Page<ServiceDTO> servicePage = serviceCatalogueService.getServices(search, pageable);

        model.addAttribute("servicePage", servicePage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", servicePage); // Reference for the pagination logic
        model.addAttribute("menuGroup", "SETTINGS");

        // Extract sort information to maintain state in pagination links
        if (pageable.getSort().isSorted()) {
            model.addAttribute("sortField", pageable.getSort().iterator().next().getProperty());
            model.addAttribute("sortDir", pageable.getSort().iterator().next().getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "name");
            model.addAttribute("sortDir", "asc");
        }

        return "workflow/service-list";
    }

    // ----------------------------------------------------------------------
    // 2. CREATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    @GetMapping("/new")
    public String showCreateForm(Model model, @PageableDefault(size = 100) Pageable pageable) {
        log.debug("Showing form for new Service creation.");

        ServiceDTO service = new ServiceDTO();
        service.setRoleIds(new ArrayList<>());

        if (service.getRoleIds() == null) {
            service.setRoleIds(new ArrayList<>());
        }
        model.addAttribute("service", service);
        model.addAttribute("allRoles", roleService.getAllRoles());

        model.addAttribute("feeStructures", feeStructureService.getFeeStructures(null, pageable).getContent());
        model.addAttribute("catalogues", catalogueService.getCatalogues(null, pageable).getContent());
        model.addAttribute("processes", processService.getProcesses(null, pageable).getContent());
        model.addAttribute("menuGroup", "SETTINGS");

        return "workflow/service-form";
    }

    @PostMapping
    public String createService(
            @ModelAttribute("service") ServiceDTO serviceDTO,
            RedirectAttributes redirectAttributes) {
        log.info("Handling POST request to create new service: {}", serviceDTO.getName());
        List<Long> roleIds = serviceDTO.getRoleIds();
        try {
            ServiceDTO savedService = serviceCatalogueService.createService(serviceDTO);
            if (roleIds != null && !roleIds.isEmpty()) {
                log.debug("Starting assignment of {} initial roles to new Service ID {}",
                        roleIds.size(), savedService.getServiceId());
                for (Long roleId : roleIds) {
                    if(roleId != null) {
                        serviceCatalogueService.addRoleToService(savedService.getServiceId(), roleId);
                        log.debug("Successfully linked Role ID {} to Service ID {}",
                            roleId, savedService.getServiceId());
                    }
                }
                log.info("Finished linking {} roles to Service ID {}", roleIds.size(), savedService.getServiceId());
            } else {
                log.debug("No initial roles submitted for assignment to service ID {}.", savedService.getServiceId());
            }
            redirectAttributes.addFlashAttribute("successMessage", "Service created and configured successfully.");
            return "redirect:/workflows/services";
        } catch (Exception e) {
            log.error("SERVICE CREATION FAILED for [{}]. Cause: {}",
                    serviceDTO.getName(), e.getMessage(), e); // ⬅️ Logs full stack trace (e)
            redirectAttributes.addFlashAttribute("errorMessage", "Creation failed: " + e.getMessage());
            return "redirect:/workflows/services/new";
        }
    }

    // ----------------------------------------------------------------------
    // 3. UPDATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long serviceId, Model model, RedirectAttributes redirectAttributes, @PageableDefault(size = 100) Pageable pageable) {

        try {
            ServiceDTO service = serviceCatalogueService.getServiceById(serviceId);
            model.addAttribute("service", service);

            // Load dependencies for FK dropdowns
            model.addAttribute("feeStructures", feeStructureService.getFeeStructures(null, pageable).getContent());
            model.addAttribute("catalogues", catalogueService.getCatalogues(null, pageable).getContent());
            model.addAttribute("processes", processService.getProcesses(null, pageable).getContent());
            model.addAttribute("menuGroup", "SETTINGS");

            model.addAttribute("allRoles", roleService.getAllRoles());

            return "workflow/service-form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Service not found.");
            return "redirect:/workflows/services";
        }
    }

    @PostMapping("/{id}")
    public String updateService(@PathVariable("id") Long serviceId, @ModelAttribute("service") ServiceDTO serviceDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling update POST for Service ID: {}", serviceId);
        try {
            serviceCatalogueService.updateService(serviceId, serviceDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Service updated successfully.");
            return "redirect:/workflows/services";
        } catch (Exception e) {
            log.error("Service update failed for {}: {}", serviceId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            return "redirect:/workflows/services/" + serviceId + "/edit";
        }
    }

    // ----------------------------------------------------------------------
    // 4. DELETE (Soft Delete)
    // ----------------------------------------------------------------------
    @GetMapping("/{id}/delete")
    public String deleteService(@PathVariable("id") Long serviceId, RedirectAttributes redirectAttributes) {
        log.warn("Handling soft delete request for Service ID: {}", serviceId);
        try {
            serviceCatalogueService.deleteService(serviceId);
            redirectAttributes.addFlashAttribute("successMessage", "Service soft-deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Service not found for deletion.");
        }
        return "redirect:/workflows/services";
    }

    // ----------------------------------------------------------------------
    // 5. AUXILIARY (M:M Link Management - Linking Role)
    // ----------------------------------------------------------------------

    // NOTE: This assumes the form posts to a /details view or an API, but we'll adapt it here:
    @PostMapping("/{serviceId}/add-role")
    public String linkRole(@PathVariable Long serviceId, @RequestParam Long roleId, RedirectAttributes redirectAttributes) {
        log.info("Attempting to link Service ID {} to Role ID {}", serviceId, roleId);
        try {
            serviceCatalogueService.addRoleToService(serviceId, roleId);
            redirectAttributes.addFlashAttribute("successMessage", "Role successfully linked to service.");
        } catch (Exception e) {
            log.error("Role linking failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        // Redirect to the detail view (assuming /details is a page that exists)
        return "redirect:/workflows/services/" + serviceId;
    }
}