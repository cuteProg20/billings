package com.samwel.srlis.actor.security;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/admin/login")
@RequiredArgsConstructor
@Slf4j
public class LoginController {


    @GetMapping
    public String login() {

        return "login";
    }

    @PostMapping
    public String redirectFromRoot(
            Model model,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String password
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            String authUsername = userDetails.getUsername();
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            System.out.println("--- Login Success Details ---");
            System.out.println("Authenticated User (from Context): " + authUsername);
            System.out.println("User submitted (if present): " + username);
            System.out.println("Role: " + role);

            model.addAttribute("postLoginUser", authUsername);
        } else {
            System.err.println("Authentication context missing after POST to /");
            return "redirect:/actor/login?error";
        }
        System.out.println("Login Passes .............!!");
        return "redirect:/dashboard";
    }
}