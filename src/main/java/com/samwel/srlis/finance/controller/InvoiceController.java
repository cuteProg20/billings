package com.samwel.srlis.finance.controller;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.utils.FileService;
import com.samwel.srlis.finance.dto.InvoiceDTO;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.finance.repository.InvoiceRepository;
import com.samwel.srlis.finance.service.InvoiceService;
import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import com.samwel.srlis.workflow.entity.Attachment;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.workflow.mapper.ApplicationMapper;
import com.samwel.srlis.workflow.mapper.junction.ApplicationApprovalMapper;
import com.samwel.srlis.workflow.repository.ApplicationApprovalRepository;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import com.samwel.srlis.workflow.repository.ApprovalStageRepository;
import com.samwel.srlis.workflow.repository.AttachmentRepository;
import com.samwel.srlis.workflow.service.ApplicationApprovalService;
import com.samwel.srlis.workflow.service.ApplicationService;
import com.samwel.srlis.workflow.service.ApprovalStageService;
import com.samwel.srlis.workflow.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.samwel.srlis.workflow.controller.ApplicationController.UPLOAD_DIR;



@Controller // Use @Controller for Thymeleaf views
    @RequestMapping("/finance/invoices")
@RequiredArgsConstructor
@Slf4j
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;
    private final AttachmentRepository attachmentRepository;
    private final AttachmentService attachmentService;
    private final FileService fileService;
    private final ApplicationService applicationService;
    private final ApplicationMapper applicationMapper;
    private final ApplicationRepository applicationRepository;
    private final ApplicationApprovalService applicationApprovalService;
    private final ApprovalStageService approvalStageService;
    private final ApprovalStageRepository approvalStageRepository;
    private final ApplicationApprovalRepository applicationApprovalRepository;
    private final ApplicationApprovalMapper applicationApprovalMapper;
    private final InvoiceService invoiceService;

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        InvoiceDTO invoice = invoiceService.findById(id);
        model.addAttribute("invoice",     invoice);
        model.addAttribute("activeMenu",  "invoices");
        return "invoice/detail";
    }

    @GetMapping("/application/{applicationId}")
    public String listForApplication(@PathVariable Long applicationId, Model model) {
        List<InvoiceDTO> invoices = invoiceService.findAllForApplication(applicationId);
        model.addAttribute("invoices",      invoices);
        model.addAttribute("applicationId", applicationId);
        return "invoice/list";
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        invoiceService.cancel(id);
        ra.addFlashAttribute("warning", "Invoice cancelled.");
        return "redirect:/invoices/" + id;
    }

    @PostMapping("/{id}/waive")
    @PreAuthorize("hasRole('ADMIN')")
    public String waive(@PathVariable Long id,
                        @RequestParam String reason,
                        RedirectAttributes ra) {
        invoiceService.waive(id, reason);
        ra.addFlashAttribute("success", "Invoice waived.");
        return "redirect:/invoices/" + id;
    }

    /// /===================================

//    @GetMapping("/view/{invoiceId}")
//    public String viewInvoice(
//            @PathVariable Long invoiceId,
//            RedirectAttributes redirectAttributes) {
//        log.info("View Invoice {}", invoiceId);
//
//        return "redirect:/workflows/applications";
//    }
//
//    @PostMapping("/submit/{invoiceId}")
//    @Transactional // Ensures all DB changes succeed or fail together
//    public String handlePayment(
//            @PathVariable Long invoiceId,
//            @RequestParam("referenceNumber") String referenceNumber,
//            @RequestParam("paymentProof") MultipartFile paymentProof,
//            @RequestParam(value = "amountPaid", required = false) String amountPaid,
//            RedirectAttributes redirectAttributes) {
//
//        log.info("Processing Invoice Payment for ID: {}", invoiceId);
//
//        try {
//            // 1. Fetch Invoice with its Application in one go (if possible via fetch join)
//            Invoice invoice = invoiceRepository.findById(invoiceId)
//                    .orElseThrow(() -> new ResourceNotFoundException("Invoice", "id", invoiceId));
//
//            if (paymentProof != null && !paymentProof.isEmpty()) {
//                // 2. High-Performance File Saving (Streaming instead of loading bytes into RAM)
//                String fileName = System.currentTimeMillis() + "_" + paymentProof.getOriginalFilename();
//                Path targetPath = Paths.get(UPLOAD_DIR).resolve(fileName);
//                Files.createDirectories(targetPath.getParent());
//
//                try (InputStream is = paymentProof.getInputStream()) {
//                    Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
//                }
//
//                // 3. Prepare Attachment
//                Attachment proof = Attachment.builder()
//                        .fileName(paymentProof.getOriginalFilename())
//                        .fileType(paymentProof.getContentType())
//                        .type(Attachment.AttachmentType.PAYMENT)
//                        .filePath(targetPath.toString())
//                        .fileSize(paymentProof.getSize())
//                        .fieldName("paymentProof")
//                        .invoice(invoice)
//                        .application(invoice.getApplication())
//                        .createdAt(LocalDateTime.now())
//                        .updatedAt(LocalDateTime.now())
//                        .build();
//
//                // 4. Update Invoice State
//                invoice.addPaymentProof(proof);
//                invoice.setStatus(Invoice.InvoiceStatus.PAID);
//                invoice.setUpdatedAt(LocalDateTime.now());
//
//                // 5. Update Application (Accessing via Invoice relationship is faster than re-fetching)
//                Application application = applicationRepository
//                        .findById(invoice.getApplication()
//                                .getApplicationId()).orElseThrow(() -> new ResourceNotFoundException("Application", "id", invoice.getApplication()));
//
//                ApprovalStage nextOpt = approvalStageRepository.findByProcessProcessIdAndSequence(
//                        application.getProcessId(), application.getCurrentSequence() + 1).get();
//                application.setPaymentStatus(Application.PaymentStatus.PAID);
//                application.setStatus(Application.ApplicationStatus.PAID_IN_PROGRESS);
//                application.setCurrentStageName(nextOpt.getApprovalFLow());
//                application.setCurrentApprovalLevel(nextOpt.getApprovalFLow());
//                application.setCurrentSequence(nextOpt.getSequence());
//                application.setUpdatedAt(LocalDateTime.now());
//
//                applicationRepository.save(application);
//
//                Optional<ApplicationApproval> byApplicationApplicationIdAndIsCurrentTrue = applicationApprovalRepository.findByApplicationApplicationIdAndIsCurrentTrue(application.getApplicationId());
//
//                if(byApplicationApplicationIdAndIsCurrentTrue.isPresent()){
//                    ApplicationApproval applicationApproval = byApplicationApplicationIdAndIsCurrentTrue.get();
//                    applicationApproval.setIsCurrent(false);
//                    applicationApproval.setUpdatedAt(LocalDateTime.now());
//                    applicationApprovalRepository.save(applicationApproval);
//                }
//
//                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//
//                ApplicationApproval applicationApproval = new ApplicationApproval();
//
//                applicationApproval.setApplication(application);
//                applicationApproval.setApprovalStage(nextOpt);
//                applicationApproval.setCreatedAt(LocalDateTime.now());
//                applicationApproval.setComments(nextOpt.getApprovalFLow());
//                applicationApproval.setIsCurrent(true);
//                applicationApproval.setActedAt(LocalDateTime.now());
//                applicationApproval.setCreatedBy(authentication.getPrincipal().toString());
//                applicationApproval.setAction(ApplicationApproval.ApprovalAction.PROOF_OF_PAYMENT);
//
//                applicationApprovalRepository.save(applicationApproval);
//
//                // 7. Single Save (Cascade handles Attachment and Application update via Invoice save)
//                invoiceRepository.save(invoice);
//
//                log.info("Payment processed successfully for Invoice ID: {}", invoiceId);
//            }
//            redirectAttributes.addFlashAttribute("success", "Payment proof uploaded successfully.");
//
//        } catch (Exception e) {
//            log.error("Error processing payment for invoice {}: {}", invoiceId, e.getMessage());
//            redirectAttributes.addFlashAttribute("error", "Failed to upload proof: " + e.getMessage());
//        }
//        return "redirect:/workflows/applications";
//    }
}
