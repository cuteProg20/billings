package com.samwel.srlis.finance.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.finance.dto.ExchangeRateDTO;
import com.samwel.srlis.finance.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/finance/exchange-rates")
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    private static final String TEMPLATE_BASE = "finance/exchange-rate";

    // --- List View ---
    @GetMapping
    public String listExchangeRates(Model model) {
        List<ExchangeRateDTO> rates = exchangeRateService.getAll();
        model.addAttribute("rates", rates);
        model.addAttribute("menuGroup", "BILLING");
        return TEMPLATE_BASE + "-list";
    }

    // --- Create Form ---
    @GetMapping("/new")
    public String createForm(Model model) {
        if (!model.containsAttribute("rate")) {
            model.addAttribute("rate", new ExchangeRateDTO());
            model.addAttribute("menuGroup", "BILLING");
        }
        return TEMPLATE_BASE + "-form";
    }

    // --- Edit Form ---
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long rateId, Model model) {
        try {
            if (!model.containsAttribute("rate")) {
                ExchangeRateDTO rate = exchangeRateService.getById(rateId);
                model.addAttribute("rate", rate);
                model.addAttribute("menuGroup", "BILLING");
            }
            return TEMPLATE_BASE + "-form";
        } catch (ResourceNotFoundException e) {
            return "redirect:/error";
        }
    }

    // --- Save/Update ---
    @PostMapping
    public String saveRate(@ModelAttribute("rate") ExchangeRateDTO rateDTO,
                           RedirectAttributes redirectAttributes) {

        if (rateDTO.getRate() == null || rateDTO.getRate().compareTo(BigDecimal.ZERO) <= 0) {
            redirectAttributes.addFlashAttribute("rate", rateDTO);
            redirectAttributes.addFlashAttribute("errorMessage", "Exchange rate must be a positive value.");
            return "redirect:/finance/exchange-rates/new";
        }

        ExchangeRateDTO savedRate = exchangeRateService.save(rateDTO);
        redirectAttributes.addFlashAttribute("successMessage",
                "Exchange Rate " + savedRate.getRate() + " saved successfully.");
        return "redirect:/finance/exchange-rates";
    }

    // --- Delete ---
    @PostMapping("/delete/{id}")
    public String deleteRate(@PathVariable("id") Long rateId, RedirectAttributes redirectAttributes, Model model) {
        try {
            exchangeRateService.delete(rateId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Exchange Rate ID " + rateId + " deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        model.addAttribute("menuGroup", "BILLING");
        return "redirect:/finance/exchange-rates";
    }
}