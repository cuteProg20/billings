package com.samwel.srlis.actor.controller;

import com.samwel.srlis.actor.dto.PermissionDTO;
import com.samwel.srlis.actor.dto.RoleDTO;
import com.samwel.srlis.actor.service.PermissionService;
import com.samwel.srlis.actor.service.RoleService;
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
import java.util.List;

@Controller
@RequestMapping("/actors/roles")
@RequiredArgsConstructor
@Slf4j
public class RoleController  {

    private final RoleService roleService;
    private final PermissionService permissionService; // To load permission list for M:M management

    @GetMapping
    public String listRoles(Model model, @PageableDefault(size = 10, sort = "name") Pageable pageable,
                            @RequestParam(required = false) String search) {
        log.debug("GET request for role list. Search: {}", search);
        Page<RoleDTO> rolePage = roleService.getRoles(search, pageable);
        model.addAttribute("rolePage", rolePage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/role-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("role", new RoleDTO());
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/role-form";
    }

    @PostMapping
    public String createRole(@ModelAttribute("role") RoleDTO roleDTO, RedirectAttributes redirectAttributes) {
        try {
            roleService.createRole(roleDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Role created successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/actors/roles/new";
        }

        return "redirect:/actors/roles";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            RoleDTO role = roleService.getRoleById(id);
            model.addAttribute("role", role);

            // Load Permissions for the M:M assignment panel
            List<PermissionDTO> allPermissions = permissionService.getAllPermissions();
            model.addAttribute("allPermissions", allPermissions);
            model.addAttribute("menuGroup", "USER_MGMT");

            return "actor/role-form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Role not found.");
            return "redirect:/actors/roles";
        }
    }

    @PostMapping("/{id}")
    public String updateRole(@PathVariable("id") Long id, @ModelAttribute("role") RoleDTO roleDTO, RedirectAttributes redirectAttributes, Model model) {
        try {
            roleService.updateRole(id, roleDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Role updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            return "redirect:/actors/roles/" + id + "/edit";
        }
        model.addAttribute("menuGroup", "USER_MGMT");
        return "redirect:/actors/roles";
    }

    @GetMapping("/{id}/delete")
    public String deleteRole(@PathVariable("id") Long id, RedirectAttributes redirectAttributes,  Model model) {
        try {
            roleService.deleteRole(id);
            redirectAttributes.addFlashAttribute("successMessage", "Role soft-deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Role not found for deletion.");
        }
        model.addAttribute("menuGroup", "USER_MGMT");
        return "redirect:/actors/roles";
    }

    // M:M LINK MANAGEMENT ENDPOINTS (Typically used from a detail view or AJAX)
    @PostMapping("/{roleId}/permissions/add")
    public String addPermission(@PathVariable Long roleId, @RequestParam Long permissionId,
                                RedirectAttributes redirectAttributes, Model model) {
        try {
            roleService.addPermissionToRole(roleId, permissionId);
            redirectAttributes.addFlashAttribute("successMessage", "Permission linked successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        model.addAttribute("menuGroup", "USER_MGMT");
        return "redirect:/actors/roles/" + roleId + "/edit"; // Redirect back to edit view
    }

    @GetMapping("/{roleId}/permissions/remove/{permissionId}")
    public String removePermission(@PathVariable Long roleId, @PathVariable Long permissionId,
                                   RedirectAttributes redirectAttributes,  Model model) {
        try {
            roleService.removePermissionFromRole(roleId, permissionId);
            redirectAttributes.addFlashAttribute("successMessage", "Permission unlinked successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        model.addAttribute("menuGroup", "USER_MGMT");
        return "redirect:/actors/roles/" + roleId + "/edit";
    }
}