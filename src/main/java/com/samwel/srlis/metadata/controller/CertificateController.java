package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.service.SurveyorService;
import com.samwel.srlis.core.service.ReportService;
import com.samwel.srlis.metadata.dto.CertificateDTO;
import com.samwel.srlis.metadata.entity.Certificate;
import com.samwel.srlis.metadata.service.CertificateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.samwel.srlis.metadata.utils.ReportUtil;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Thymeleaf Controller for Certificate management
 * All views are under templates/metadata/certificate-*.html
 */
@Slf4j
@Controller
@RequestMapping("/metadata/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;
    private final ReportService reportUtil;
    private final ResourceLoader resourceLoader;
    private final SurveyorService surveyorService;

    /**
     * LIST PAGE - Main certificate listing with pagination, search & sorting
     */
    @GetMapping
    public String listCertificates(
            Model model,
            @PageableDefault(size = 15, sort = "issueDate", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET /metadata/certificates - Search: {}, Page: {}", search, pageable.getPageNumber());

        // Service returns Page<CertificateDTO> - fully mapped, no entities
        Page<CertificateDTO> certificatePage = certificateService.getCertificates(search, pageable);

        // Core data for Thymeleaf
        model.addAttribute("certificatePage", certificatePage);
        model.addAttribute("page", certificatePage);
        model.addAttribute("searchTerm", search != null ? search.trim() : "");

        // Sorting state for Thymeleaf links
        if (pageable.getSort().isSorted()) {
            var order = pageable.getSort().iterator().next();
            model.addAttribute("sortField", order.getProperty());
            model.addAttribute("sortDir", order.getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "issueDate");
            model.addAttribute("sortDir", "desc");
        }

        model.addAttribute("menuGroup", "METADATA");   // or "CERTIFICATES" - choose your menu

        return "metadata/certificate-list";   // ← Create this template next
    }

    /**
     * DETAIL / VIEW SINGLE CERTIFICATE
     */
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> viewCertificate(@PathVariable Long id) {
        try {
            log.info("Generating certificate PDF for license/application ID: {}", id);

            // Fetch single record
            CertificateDTO certificate = certificateService.findByApplicationId(id)
                    .orElseThrow(() -> new RuntimeException("Certificate not found"));

            List<CertificateDTO> data = List.of(certificate);

            String jasperPath = "classpath:reports/compiled/provisional_registration_certificate.jasper";

            if (certificate.getSurveyorId() != null) {
                Surveyor surveyor = surveyorService.getBySurveyorId(certificate.getSurveyorId())
                        .orElseThrow(() -> new RuntimeException("Surveyor not found"));

                if (surveyor.getPlannerType().equals(Surveyor.PlannerType.CONSULTANT)
                        || surveyor.getPlannerType().equals(Surveyor.PlannerType.FULLY_REGISTERED)) {
                    jasperPath = "classpath:reports/compiled/fully_registered_certificate.jasper";
                } else if (surveyor.getPlannerType().equals(Surveyor.PlannerType.FIRM)) {
                    jasperPath = "classpath:reports/compiled/surveying_firm_registration_certificate.jasper";
                }
            }

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("REPORT_TITLE", "Full Registration Certificate");
            parameters.put("GENERATED_BY", "SRLIS System");
            parameters.put("PRINTED_DATE", LocalDateTime.now());

            byte[] pdfBytes = reportUtil.generateReport(
                    data,
                    jasperPath,
                    parameters,
                    ReportUtil.ReportFormat.PDF,
                    resourceLoader
            );

            String fileName = "Full_Registration_Certificate_" + certificate.getCertificateId() + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.inline().filename(fileName).build());

            return ResponseEntity.ok().headers(headers).body(pdfBytes);
        } catch (Exception e) {
            log.error("Certificate PDF generation failed for ID: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * GENERATE NEW CERTIFICATE (from approved Application)
     * Usually called from Application detail page or approval flow
     */
    @PostMapping("/generate/{applicationId}")
    public String generateCertificate(@PathVariable Long applicationId,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {

        log.info("POST /metadata/certificates/generate/{} - Generating certificate", applicationId);
        authentication  = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        try {
            CertificateDTO generated = certificateService.generateCertificate(new Surveyor(),  user, applicationId);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Certificate #" + generated.getCertificateNumber() + " generated successfully!");

            // Redirect to the new certificate detail
            return "redirect:/metadata/certificates/" + generated.getCertificateId();

        } catch (RuntimeException e) {
            log.error("Failed to generate certificate for application {}", applicationId, e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/metadata/certificates";
        }
    }

    /**
     * REVOKE CERTIFICATE (example action)
     */
    @PostMapping("/{id}/revoke")
    public String revokeCertificate(@PathVariable Long id,
                                    @RequestParam String reason,
                                    RedirectAttributes redirectAttributes) {

        log.info("POST /metadata/certificates/{}/revoke - Reason: {}", id, reason);

        certificateService.revokeCertificate(id, reason);

        redirectAttributes.addFlashAttribute("successMessage", "Certificate revoked successfully.");
        return "redirect:/metadata/certificates/" + id;
    }

    /**
     * UPDATE STATUS (optional - can be extended)
     */
    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String newStatus,
                               RedirectAttributes redirectAttributes) {

        Certificate.CertificateStatus status = Certificate.CertificateStatus.valueOf(newStatus.toUpperCase());

        certificateService.updateStatus(id, status);

        redirectAttributes.addFlashAttribute("successMessage", "Status updated to " + status.getDisplayName());
        return "redirect:/metadata/certificates/" + id;
    }
}
