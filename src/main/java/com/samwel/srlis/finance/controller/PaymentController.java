// package com.samwel.srlis.finance.controller.web
package com.samwel.srlis.finance.controller;

import com.samwel.srlis.finance.dto.InvoiceDTO;
import com.samwel.srlis.finance.dto.PaymentDTO;
import com.samwel.srlis.finance.entity.Payment;
import com.samwel.srlis.finance.service.InvoiceService;
import com.samwel.srlis.finance.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/finance/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final InvoiceService invoiceService;

    // ── PAYMENT FORM ──────────────────────────────────────────────────────────

    @GetMapping("/invoices/{invoiceId}/pay")
    public String paymentForm(@PathVariable Long invoiceId, Model model) {
        InvoiceDTO invoice = invoiceService.findById(invoiceId);
        model.addAttribute("invoice",    invoice);
        model.addAttribute("payment",    PaymentDTO.builder()
                .invoiceId(invoiceId)
                .applicationId(invoice.getApplicationId())
                .amountTZS(invoice.getBalance())
                .build());
        model.addAttribute("methods",    Payment.PaymentMethod.values());
        model.addAttribute("activeMenu", "payments");
        return "payment/form";
    }

    @PostMapping("/invoices/{invoiceId}/pay")
    public String recordPayment(@PathVariable Long invoiceId,
                                @Valid @ModelAttribute("payment") PaymentDTO dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("invoice", invoiceService.findById(invoiceId));
            model.addAttribute("methods", Payment.PaymentMethod.values());
            return "payment/form";
        }
        dto.setInvoiceId(invoiceId);
        PaymentDTO recorded = paymentService.recordPayment(dto);
        ra.addFlashAttribute("success",
                "Payment " + recorded.getPaymentReference()
                        + " recorded. Receipt: " + recorded.getReceiptNumber());
        return "redirect:/invoices/" + invoiceId;
    }

    // ── UPLOAD PROOF ──────────────────────────────────────────────────────────

    @PostMapping("/payments/{paymentId}/proof")
    public String uploadProof(@PathVariable Long paymentId,
                              @RequestParam("file") MultipartFile file,
                              RedirectAttributes ra) {
        PaymentDTO p = paymentService.attachProof(paymentId, file);
        ra.addFlashAttribute("success", "Payment proof uploaded.");
        return "redirect:/invoices/" + p.getInvoiceId();
    }

    // ── GEPG WEBHOOK ─────────────────────────────────────────────────────────

    @PostMapping("/api/payments/gepg-callback")
    @ResponseBody
    public ResponseEntity<String> gepgCallback(@RequestParam String billId,
                                               @RequestParam String paymentRef,
                                               @RequestParam String amount,
                                               @RequestParam String currency) {
        paymentService.handleGepgCallback(billId, paymentRef, amount, currency);
        return ResponseEntity.ok("ACK");
    }


    /// /=========================== It ends here

    // ==============================
    // List All Payments (Dashboard)
    // ==============================
//    @GetMapping
//    public String listAllPayments(
//            @RequestParam(required = false) String transactionId,
//            @RequestParam(required = false) Long paymentId,
//            Model model) {
//
//        List<PaymentDTO> payments;
//
//        if (paymentId != null) {
//            PaymentDTO payment = paymentService.findByPaymentId(paymentId);
//            payments = List.of(payment);
//            model.addAttribute("searchMessage", "Showing payment with ID: " + paymentId);
//        } else if (transactionId != null && !transactionId.isBlank()) {
//            PaymentDTO payment = paymentService.getPaymentByReference(transactionId);
//            payments = List.of(payment);
//            model.addAttribute("searchMessage", "Showing payment with transaction/reference: " + transactionId);
//        } else {
//            payments = paymentService.getAllPayments(); // We'll add this method below
//            model.addAttribute("searchMessage", "All recorded payments");
//        }
//
//        model.addAttribute("payments", payments);
//        model.addAttribute("pageTitle", "Payments Management");
//        model.addAttribute("menuGroup", "BILLING");
//
//        return "finance/payments-list";
//    }
//
//    // ==============================
//    // View Payment Details
//    // ==============================
//    @GetMapping("/{id}")
//    public String viewPaymentDetail(@PathVariable Long id, Model model) {
//        PaymentDTO payment = paymentService.findByPaymentId(id); // Returns DTO
//
//        model.addAttribute("payment", payment);
//        model.addAttribute("pageTitle", "Payment Details: " + payment.getPaymentReference());
//
//        // Also load related application info
//        model.addAttribute("applicationNumber", payment.getApplicationNumber());
//        model.addAttribute("menuGroup", "BILLING");
//
//        return "finance/payments-detail";
//    }
//
//    // ==============================
//    // Search Form (optional separate page)
//    // ==============================
//    @GetMapping("/search")
//    public String searchForm(Model model) {
//        model.addAttribute("pageTitle", "Search Payment");
//        model.addAttribute("menuGroup", "BILLING");
//        return "finance/payments/search";
//    }
}