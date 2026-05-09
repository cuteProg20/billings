package com.samwel.srlis.finance.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/finance/AnnualSubscription")
public class AnnualSubscriptionController {

    @GetMapping
    public String  listAnnualSubscription( Model model ) {
        model.addAttribute("menuGroup", "BILLING");
        return "finance/annualSubscription-list";
    }


    @GetMapping ("/new")
    public String newAnnualSubscription( Model model ) {
        model.addAttribute("menuGroup", "BILLING");
        return "finance/annualSubscription-form";
    }
}
