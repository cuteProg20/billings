package com.samwel.srlis.core.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard() {
        return "internal-home";
    }

    @GetMapping("/home")
    public String home() {
        return "dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        System.out.println("Setting menuGroup to: USER_MGMT"); // Debug log
        model.addAttribute("menuGroup", "USER_MGMT");
        return "actor/user-dashboard";
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        System.out.println("Setting menuGroup to: SETTINGS"); // Debug log
        model.addAttribute("menuGroup", "SETTINGS");
        return "workflow/workflow-dashboard";
    }

    @GetMapping("/billing")
    public String billing(Model model) {
        System.out.println("Setting menuGroup to: BILLING"); // Debug log
        model.addAttribute("menuGroup", "BILLING");
        return "finance/finance-dashboard";
    }

    @GetMapping("/services")
    public String services(Model model) {
        System.out.println("Setting menuGroup to: REGISTRATION"); // Debug log
        model.addAttribute("menuGroup", "REGISTRATION");
        return "metadata/metadata-dashboard";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        System.out.println("Setting menuGroup to: REPORTS"); // Debug log
        model.addAttribute("menuGroup", "REPORTS");
        return "reports/reports-dashboard";
    }
}