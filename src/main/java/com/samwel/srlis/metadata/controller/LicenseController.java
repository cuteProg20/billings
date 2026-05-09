package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.core.service.ReportService;
import com.samwel.srlis.metadata.dto.LicenseDTO;
import com.samwel.srlis.metadata.service.LicenseService;
import com.samwel.srlis.metadata.utils.ReportUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



@Slf4j
@Controller
@RequestMapping("/metadata/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;
    private final ResourceLoader resourceLoader;
    private final ReportService reportUtil;

    @GetMapping
    public String listLicenses(
            Model model,
            @PageableDefault(size = 15, sort = "issueDate", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search) {

        log.debug("GET /metadata/licenses - Search: {}", search);

        Page<LicenseDTO> licensePage = licenseService.getLicenses(search, pageable);

        model.addAttribute("licensePage", licensePage);
        model.addAttribute("page", licensePage);
        model.addAttribute("searchTerm", search != null ? search.trim() : "");

        if (pageable.getSort().isSorted()) {
            var order = pageable.getSort().iterator().next();
            model.addAttribute("sortField", order.getProperty());
            model.addAttribute("sortDir", order.getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "issueDate");
            model.addAttribute("sortDir", "desc");
        }

        model.addAttribute("menuGroup", "METADATA");

        return "metadata/license-list";
    }


    @GetMapping("/{applicationId}")
    @ResponseBody
    public ResponseEntity<byte[]> viewLicenseCertificate(@PathVariable Long applicationId) {
        try {
            log.info("Generating certificate PDF for license/application ID: {}", applicationId);

            // Fetch single record
            LicenseDTO license = licenseService.findByApplicationId(applicationId)
                    .orElseThrow(() -> new RuntimeException("License not found"));

            List<LicenseDTO> data = List.of(license);

            String jasperPath = "classpath:reports/compiled/fully_registered_license.jasper";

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

            String fileName = "Full_Registration_License_" + license.getLicenseNumber() + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.inline().filename(fileName).build());

            return ResponseEntity.ok().headers(headers).body(pdfBytes);

        } catch (Exception e) {
            log.error("Certificate PDF generation failed for ID: {}", applicationId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{id}/revoke")
    public String revokeLicense(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        licenseService.revokeLicense(id);
        redirectAttributes.addFlashAttribute("successMessage", "License revoked successfully.");
        return "redirect:/metadata/licenses/" + id;
    }
}