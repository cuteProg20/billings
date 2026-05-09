package com.samwel.srlis.actor.controller;

import com.samwel.srlis.actor.dto.PermissionDTO;
import com.samwel.srlis.actor.dto.RoleDTO;
import com.samwel.srlis.actor.service.PermissionService;
import com.samwel.srlis.actor.service.RoleService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page; // Needed for the method signature
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/actors/permissions")
@RequiredArgsConstructor
@Slf4j
public class PermissionController {

    private final PermissionService permissionService;
    private final RoleService roleService;

    // ----------------------------------------------------------------------
    // 1. READ (List with Pagination/Search) - ADDED
    // ----------------------------------------------------------------------
    /**
     * GET /actors/permissions : Displays the list of permissions with pagination and search.
     */
    @GetMapping
    public String listPermissions(
            Model model,
            @PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET request for permission list. Search: {}", search);

        // Call the service layer method that includes pagination and search logic
        Page<PermissionDTO> permissionPage = permissionService.getPermissions(search, pageable);

        model.addAttribute("permissionPage", permissionPage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", permissionPage); // Used by Thymeleaf for pagination rendering
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/permission-list";
    }

    // ----------------------------------------------------------------------
    // 2. CREATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    @GetMapping("/new")
    public String showCreateForm(Model model, @PageableDefault(size = 100) Pageable pageable) {
        log.debug("Showing form for new permission creation.");
        model.addAttribute("permission", new PermissionDTO());

        List<RoleDTO> allRoles = roleService.getAllRoles();
        model.addAttribute("allRoles", allRoles);
        model.addAttribute("menuGroup", "USER_MGMT");

        return "actor/permission-form";
    }

    /**
     * POST /actors/permissions : Handles form submission to create a new permission.
     */
    @PostMapping
    public String createPermission(
            @ModelAttribute("permission") PermissionDTO permissionDTO,
            @RequestParam(value = "roleIdToAssign", required = false) Long roleIdToAssign,
            RedirectAttributes redirectAttributes) {

        log.info("Handling creation POST for new permission.");

        try {
            PermissionDTO createdPermission = permissionService.createPermission(permissionDTO);

            if (roleIdToAssign != null) {
                log.debug("Assigning initial role ID {} to new permission {}", roleIdToAssign, createdPermission.getPermissionId());
                // Assuming RoleService.addPermissionToRole exists and works:
                roleService.addPermissionToRole(roleIdToAssign, createdPermission.getPermissionId());
                log.info("Successfully linked new permission {} to Role ID {}", createdPermission.getPermissionId(), roleIdToAssign);
            }

            redirectAttributes.addFlashAttribute("successMessage", "Permission created and linked successfully.");
            return "redirect:/actors/permissions";
        } catch (IllegalArgumentException e) {
            log.error("Permission creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/actors/permissions/new";
        }
    }

    // ----------------------------------------------------------------------
    // 3. UPDATE (Show Form)
    // ----------------------------------------------------------------------
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes, @PageableDefault(size = 100) Pageable pageable) {
        try {
            PermissionDTO permission = permissionService.getPermissionById(id);
            model.addAttribute("permission", permission);

            // Load ALL available Roles for the assignment panel
            List<RoleDTO> allRoles = roleService.getAllRoles();
            model.addAttribute("allRoles", allRoles);
            model.addAttribute("menuGroup", "USER_MGMT");

            return "actor/permission-form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Permission not found.");
            return "redirect:/actors/permissions";
        }
    }

    // ... (updatePermission, deletePermission, and M:M link methods omitted for brevity) ...
}