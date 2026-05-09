package com.samwel.srlis.actor.controller;

import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.service.PasswordResetService;
import com.samwel.srlis.actor.service.RoleService;
import com.samwel.srlis.actor.service.UserRoleService;
import com.samwel.srlis.actor.service.UserService;
import com.samwel.srlis.core.exception.ResourceNotFoundException; // Assuming this class exists
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/actors/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final UserRoleService userRoleService;
    private final RoleService roleService;
    private final PasswordResetService passwordResetService;

    // ----------------------------------------------------------------------
    // 1. READ (List with Pagination/Search)
    // ----------------------------------------------------------------------

    @GetMapping
    public String listUsers(
            Model model,
            @PageableDefault(size = 10, sort = "lastName") Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String userTypeFilter) {

        log.debug("GET request for user list. Search: {}, Filter: {}", search, userTypeFilter);

        // NOTE: You would need to update UserService.getUsers() to accept the userTypeFilter.
        // For simplicity here, we assume filtering is done solely by the search term for now.
        // If 'userTypeFilter' is not null, we could pass it to the service method.

        Page<UserDTO> userPage = userService.getUsers(search, userTypeFilter, pageable);

        model.addAttribute("userPage", userPage);
        model.addAttribute("searchTerm", search);
        model.addAttribute("userTypeFilter", userTypeFilter);
        model.addAttribute("page", userPage);
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/user-list";
    }

    // ----------------------------------------------------------------------
    // 2. CREATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    /**
     * GET /actors/users/new : Displays the form to create a new User.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        log.debug("Showing form for new user creation.");
        UserDTO newUser = new UserDTO();
        newUser.setUserType(User.UserType.INTERNAL);
        model.addAttribute("user", newUser);
        model.addAttribute("allRoles", roleService.getAllRoles());
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/user-form-internal";
    }

    /**
     * POST /actors/users : Handles form submission to create a new User.
     */
    @PostMapping
    public String createUser(@ModelAttribute("user") UserDTO userDTO, RedirectAttributes redirectAttributes, Model model) {
        log.info("Handling creation POST for new user: {} {}", userDTO.getFirstName(), userDTO.getLastName());
        try {
            userService.createUser(userDTO);
            redirectAttributes.addFlashAttribute("successMessage", "User created successfully.");
            return "redirect:/actors/users";
        } catch (IllegalArgumentException e) {
            log.error("User creation failed due to validation: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            // Redirect back to form or use Model for field errors (simplifying to redirect)
            return "redirect:/actors/users/new";
        }

    }

    // ----------------------------------------------------------------------
    // 3. UPDATE (Show Form and Handle Submission)
    // ----------------------------------------------------------------------

    /**
     * GET /actors/users/{id}/edit : Displays the form pre-filled for editing.
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long userId, Model model, RedirectAttributes redirectAttributes) {
        try {
            UserDTO user = userService.getUserById(userId);
            model.addAttribute("user", user);
            boolean isInternal = user.getDesignation() != null && !user.getDesignation().isEmpty();

            if (isInternal) {
                model.addAttribute("allRoles", roleService.getAllRoles());
                return "actor/user-form-internal";
            } else {
                return "actor/user-form-external";
            }
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "User not found.");
            return "redirect:/actors/users";
        }
    }

    @GetMapping("/new/external")
    public String showCreateExternalForm(Model model) {
        log.debug("Showing form for new External user.");
        model.addAttribute("user", new UserDTO());
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/user-form-external";
    }

    /**
     * GET /actors/users/new/internal : Shows the form for internal staff (full fields + roles).
     */
    @GetMapping("/new/internal")
    public String showCreateInternalForm(Model model) {
        log.debug("Showing form for new Internal user.");
        model.addAttribute("user", new UserDTO());
        // Load roles for initial assignment
        model.addAttribute("allRoles", roleService.getAllRoles());
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/user-form-internal";
    }

    /**
     * POST /actors/users/{id} : Handles form submission to update an existing User.
     * Note: Uses POST and path variable for RESTful action completion.
     */
    @PostMapping("/{id}")
    public String updateUser(@PathVariable("id") Long userId, @ModelAttribute("user") UserDTO userDTO, RedirectAttributes redirectAttributes) {
        log.info("Handling update POST for user ID: {}", userId);
        try {
            userService.updateUser(userId, userDTO);
            redirectAttributes.addFlashAttribute("successMessage", "User updated successfully.");
            return "redirect:/actors/users";
        } catch (Exception e) {
            log.error("User update failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            return "redirect:/actors/users/" + userId + "/edit";
        }
    }

    // ----------------------------------------------------------------------
    // 4. DELETE (Soft Delete via GET link)
    // ----------------------------------------------------------------------

    /**
     * GET /actors/users/{id}/delete : Performs a soft delete and redirects.
     */
    @GetMapping("/{id}/delete")
    public String deleteUser(@PathVariable("id") Long userId, RedirectAttributes redirectAttributes) {
        log.warn("Handling soft delete request for user ID: {}", userId);
        try {
            userService.deleteUser(userId);
            redirectAttributes.addFlashAttribute("successMessage", "User successfully disabled (soft deleted).");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "User not found for deletion.");
        }
        return "redirect:/actors/users";
    }

    @PostMapping("/{userId}/assign-role")
    public String assignRole(@PathVariable Long userId, @RequestParam Long roleId, RedirectAttributes ra) {
        // Uses the UserRoleService
        userRoleService.assignRoleToUser(userId, roleId);
        return "redirect:/actors/users/" + userId + "/edit";
    }

    // Forgot password — show form
    @GetMapping("/create-account")
    public String showCreateAccountForm(Model model) {
        // Add the missing object that the template is looking for
        model.addAttribute("userDTO", new UserDTO());
        return "actor/create-account";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        return "actor/forgot-password";
    }

    // Forgot password — handle email submission
    @PostMapping("/reset-password")
    public String forgotPasswordSubmit(
            @RequestParam String email,
            RedirectAttributes redirectAttrs) {
        log.info("Password reset requested for: {}", email);
        try {
            passwordResetService.sendResetLink(email);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Reset link sent! Please check your inbox.");
        } catch (Exception e) {
            log.warn("Reset failed for {}: {}", email, e.getMessage());
            redirectAttrs.addFlashAttribute("errorMessage",
                    "No account found with that email address.");
            redirectAttrs.addFlashAttribute("email", email);
        }
        return "redirect:/actor/users/reset-password";
    }

    // Reset password — show new password form (from email link)
    @GetMapping("/reset-password/confirm")
    public String resetPasswordForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset-password"; // → templates/auth/reset-password.html
    }

    // Reset password — save new password
    @PostMapping("/reset-password/confirm")
    public String resetPasswordSubmit(
            @RequestParam String token,
            @RequestParam String newPassword,
            RedirectAttributes redirectAttrs) {
        try {
            passwordResetService.resetPassword(token, newPassword);
            redirectAttrs.addFlashAttribute("successMessage",
                    "Password updated! You can now log in.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/actors/users/reset-password/confirm?token=" + token;
        }
    }

    @PostMapping("/create-account")
    public String createUserAccount(
            @ModelAttribute("userDTO") @Valid UserDTO userDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            log.error("User creation failed due to validation errors: {}", result.getAllErrors());
            return "actor/create-account";
        }
        try {
            userDTO.setUserType(User.UserType.EXTERNAL);
            userDTO.setRoleNames(List.of("USER"));
            userDTO.setCommunicationEmail(userDTO.getEmail());
            userService.createUser(userDTO);
            redirectAttributes.addFlashAttribute("message", "User created successfully!");
            log.info("User created successfully: {}", userDTO);
            return "redirect:/actors/users"; // Redirect to a list view or success page
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating user: " + e.getMessage());
            log.error("Error creating user: {}", e.getMessage());
            return "redirect:/actor/create-account";
        }
    }

    @GetMapping("/fine-list")
    public String Fines() {
        // Return the path relative to src/main/resources/templates/
        return "actor/user-fine";
    }

    @GetMapping("/dashboard")
    public String Dashboard() {
        return "actor/user-dashboard";
    }

    @GetMapping("/logout")
    public String logout(jakarta.servlet.http.HttpSession session) {
        // Invalidate the session to clear user data
        session.invalidate();

        // Redirect to login page with a logout parameter
        return "redirect:/login?logout";
    }

}
