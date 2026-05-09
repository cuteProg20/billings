package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.metadata.dto.RegionDTO;
import com.samwel.srlis.metadata.dto.DistrictDTO;
import com.samwel.srlis.metadata.service.RegionService;
import com.samwel.srlis.metadata.service.DistrictService;
import com.samwel.srlis.core.service.ReportService;
import com.samwel.srlis.metadata.utils.ReportUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.ResourceLoader;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.List;



@Controller
@RequestMapping("/metadata/regions")
@RequiredArgsConstructor
@Slf4j
public class RegionController {

    private final RegionService regionService;
    private final DistrictService districtService;
    private final ResourceLoader resourceLoader;
    private final ReportService reportService;

    // --- LIST (READ) ---
    @GetMapping
    public String listRegions(
            Model model,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword
    ) {
        // --- 1. Prepare Pagination & Sorting for Service Layer ---

        // Convert 1-based page number (user) to 0-based index (Spring Data JPA)
        int pageIndex = page - 1;

        // Determine sort direction (ASC or DESC)
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(pageIndex, size, sort);

        Page<RegionDTO> regionPage = regionService.findPaginated(
                pageIndex, size, sortField, sortDir, keyword);

        model.addAttribute("regions", regionPage.getContent());

        model.addAttribute("currentPage", page); // Pass back the 1-based index
        model.addAttribute("totalPages", regionPage.getTotalPages());
        model.addAttribute("totalItems", regionPage.getTotalElements());

        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageSize", size); // Pass size back for consistency
        model.addAttribute("menuGroup", "SETTINGS");
        return "/metadata/regions-list";
    }

    // --- CREATE FORM ---
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("region")) {
            model.addAttribute("region", new RegionDTO());
        }
        return "/metadata/regions-form"; // Template: regions-form.html
    }

    @PostMapping
    public String saveRegion(@ModelAttribute("region") RegionDTO regionDTO, RedirectAttributes redirectAttributes) {
        try {
            regionService.createRegion(regionDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Region created successfully.");
        } catch (Exception e) {
            log.error("Region creation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/metadata/regions/new";
        }
        return "redirect:/metadata/regions";
    }

    // --- EDIT HUB ---
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("region")) {
            RegionDTO regionDTO = regionService.getRegionById(id);
            model.addAttribute("region", regionDTO);

            // Fetch children for display/links
            List<DistrictDTO> districts = districtService.getDistrictsByRegionId(id);
            model.addAttribute("districts", districts);
            model.addAttribute("menuGroup", "SETTINGS");
        }
        return "/metadata/regions-form"; // Template: regions-form.html
    }

    // --- UPDATE (POST) ---
    @PostMapping("/edit/{id}")
    public String updateRegion(@PathVariable Integer id, @ModelAttribute("region") RegionDTO regionDTO, RedirectAttributes redirectAttributes) {
        // ... (Update logic omitted) ...
        return "redirect:/metadata/regions";
    }

    // --- CHILD CREATION REDIRECT ---
    @GetMapping("/{id}/add-district")
    public String redirectToCreateDistrict(@PathVariable Integer id) {
        // Passes parent ID to the District controller
        return "redirect:/metadata/districts/new?regionId=" + id;
    }

    @GetMapping("/reports")
    public ResponseEntity<byte[]> generateRegionReport(
            @RequestParam(defaultValue = "PDF") ReportUtil.ReportFormat format
    ) {

        final String JASPER_RESOURCE_PATH = "classpath:reports/workflow_service.jasper";
        final String BASE_FILENAME = "regions_summary_all";

        try {
            // --- 1. Data Fetch and Initial Setup ---
            log.info("Generating region report in {} format", format);
            List<RegionDTO> regions = regionService.findAllRegions();

            if (regions.isEmpty()) {
                log.warn("No regions found for report generation");
                return ResponseEntity.notFound().build();
            }

            log.info("Found {} regions for report generation", regions.size());

            // --- 2. Determine Content Type and Extension ---
            String contentType;
            String fileExtension;

            switch (format) {
                case EXCEL:
                    contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                    fileExtension = "xlsx";
                    break;
                case CSV:
                    contentType = "text/csv";
                    fileExtension = "csv";
                    break;
                case PDF:
                default:
                    contentType = MediaType.APPLICATION_PDF_VALUE;
                    fileExtension = "pdf";
                    break;
            }

            // --- 3. Generate Report ---
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("REPORT_TITLE", "Summary Report");
            parameters.put("GENERATED_BY", "SRLIS System");

            // Use generic report service
            byte[] reportData = reportService.generateReport(regions, JASPER_RESOURCE_PATH, parameters, format, resourceLoader);

            // --- 4. Return as Attachment ---
            String filename = BASE_FILENAME + "." + fileExtension;
            log.info("Report generated successfully. Filename: {}, Size: {} bytes", filename, reportData.length);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(reportData.length)
                    .body(reportData);

        } catch (net.sf.jasperreports.engine.JRRuntimeException e) {
            log.error("JasperReports runtime exception: {}", e.getMessage(), e);
            if (e.getMessage().contains("PDF Extension") || e.getMessage().contains("jasperreports-pdf")) {
                return ResponseEntity.internalServerError()
                        .body(("PDF generation failed: Missing PDF library. Please check dependencies.").getBytes());
            }
            return ResponseEntity.internalServerError()
                    .body(("JasperReports error: " + e.getMessage()).getBytes());

        } catch (Exception e) {
            log.error("Error during report generation:", e);
            return ResponseEntity.internalServerError()
                    .body(("An unexpected error occurred: " + e.getMessage()).getBytes());
        }
    }
}