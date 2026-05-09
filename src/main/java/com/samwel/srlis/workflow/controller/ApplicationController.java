package com.samwel.srlis.workflow.controller;


import com.samwel.srlis.actor.dto.SurveyorDTO;
import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.actor.security.CustomUserDetails;
import com.samwel.srlis.actor.security.CustomUserDetailsService;
import com.samwel.srlis.actor.service.SurveyorService;
import com.samwel.srlis.actor.service.UserService;
import com.samwel.srlis.actor.utils.FileUtility;
import com.samwel.srlis.compliance.dto.AuditLogDto;
import com.samwel.srlis.compliance.service.AuditLogService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.finance.dto.InvoiceDTO;
import com.samwel.srlis.finance.entity.ProjectFee;
import com.samwel.srlis.finance.mapper.InvoiceMapper;
import com.samwel.srlis.finance.repository.InvoiceRepository;
import com.samwel.srlis.finance.repository.ProjectFeeRepository;
import com.samwel.srlis.finance.service.InvoiceService;
import com.samwel.srlis.finance.service.ProjectFeeService;
import com.samwel.srlis.metadata.dto.CertificateDTO;
import com.samwel.srlis.metadata.dto.LicenseDTO;
import com.samwel.srlis.metadata.mapper.CertificateMapper;
import com.samwel.srlis.metadata.mapper.LicenseMapper;
import com.samwel.srlis.metadata.service.CertificateService;
import com.samwel.srlis.metadata.service.LicenseService;
import com.samwel.srlis.metadata.service.RegionService;
import com.samwel.srlis.workflow.dto.ApplicationDTO;
import com.samwel.srlis.workflow.dto.AttachmentDTO;
import com.samwel.srlis.workflow.dto.ProjectDTO;
import com.samwel.srlis.workflow.dto.junction.ApplicationPanelAssessmentDto;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import com.samwel.srlis.workflow.entity.Project;
import com.samwel.srlis.workflow.entity.Service;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.workflow.mapper.ApplicationMapper;
import com.samwel.srlis.workflow.mapper.AttachmentMapper;
import com.samwel.srlis.workflow.mapper.junction.ApplicationApprovalMapper;
import com.samwel.srlis.workflow.mapper.junction.ApplicationPanelAssessmentMapper;
import com.samwel.srlis.workflow.repository.*;
import com.samwel.srlis.workflow.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;



@Controller
@RequestMapping("/workflows/applications")
@RequiredArgsConstructor
@Slf4j
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ServiceCatalogueService serviceCatalogueService;
    private final UserService userService;
    private final ProcessService processService;
    private final ApplicationApprovalService applicationApprovalService;
    private final ApplicationApprovalRepository applicationApprovalRepository;
    private final InvoiceRepository invoiceRepository;
    private final AttachmentRepository attachmentRepository;
    private final ApplicationRepository applicationRepository;
    private final InvoiceMapper invoiceMapper;
    private final ApplicationMapper applicationMapper;
    private final ApplicationApprovalMapper applicationApprovalMapper;
    private final AttachmentMapper attachmentMapper;
    private final ProcessRepository processRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final SurveyorService surveyorService;
    private final RegionService regionService;
    private final FileUtility fileUtility;
    private final ProjectFeeRepository projectFee;
    private final ProjectFeeService projectFeeService;
    private final LicenseService licenseService;
    private final CertificateService certificateService;
    private final ApplicationPanelAssessmentRepository applicationPanelAssessmentRepository;
    private final InvoiceService invoiceService;
    private final CustomUserDetailsService customUserDetailsService;
    public static final String UPLOAD_DIR = "uploads/documents/";
    private final LicenseMapper licenseMapper;
    private final CertificateMapper certificateMapper;
    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasRole('APPLICANT') or hasRole('EXTERNAL')")
    public String myApplications(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model,
                                 @PageableDefault(size = 10, sort = "dateSubmitted", direction = Sort.Direction.DESC) Pageable pageable,
                                 @RequestParam(required = false) String search) {

        log.debug("GET request for application list. Search: {}", search);

        Page<ApplicationDTO> apps = applicationService.findByUser(
                principal.getUserId(),
                PageRequest.of(page, 10, Sort.by("submittedAt").descending()));

        model.addAttribute("services",
                serviceCatalogueService.getAllServices()
                        .stream()
                        .filter(Service::getStatus)
                        .collect(Collectors.toSet()));

        model.addAttribute("applicationPage", apps);
        model.addAttribute("searchTerm", search);
        model.addAttribute("page", apps);
        model.addAttribute("menuGroup", "REGISTRATION");

        // Extract sort information to maintain state in pagination links
        if (pageable.getSort().isSorted()) {
            model.addAttribute("sortField", pageable.getSort().iterator().next().getProperty());
            model.addAttribute("sortDir", pageable.getSort().iterator().next().getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "dateSubmitted");
            model.addAttribute("sortDir", "desc");
        }
        return "workflow/application-list";
    }

    // ── STAFF: INBOX ──────────────────────────────────────────────────────────

    @GetMapping("/inbox")
    //@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public String staffInbox(@RequestParam(defaultValue = "SUBMITTED") String status,
                             @RequestParam(defaultValue = "0")         int page,
                             Model model) {
        Application.ApplicationStatus st = Application.ApplicationStatus.valueOf(status);
        Page<ApplicationDTO> apps = applicationService.findByStatus(
                st, PageRequest.of(page, 20, Sort.by("submittedAt").ascending()));

        model.addAttribute("page",          apps);
        model.addAttribute("currentStatus", status);
        model.addAttribute("statuses",      Application.ApplicationStatus.values());
        model.addAttribute("activeMenu",    "inbox");
        return "application/inbox";
    }

    // ── WIZARD STEP 1: Service selection ─────────────────────────────────────

    @GetMapping("/new")
    //@PreAuthorize("hasRole('APPLICANT') or hasRole('EXTERNAL')")
    public String newForm(Model model) {
        model.addAttribute("application", new ApplicationDTO());
        model.addAttribute("services",    serviceCatalogueService.getAllServices());
        model.addAttribute("step",        1);
        return "application/wizard";
    }

    @PostMapping("/new")
    //@PreAuthorize("hasRole('APPLICANT') or hasRole('EXTERNAL')")
    public String createApplication(@Valid @ModelAttribute("application") ApplicationDTO dto,
                                    BindingResult result,
                                    @AuthenticationPrincipal CustomUserDetails principal,
                                    Model model,
                                    RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("services", serviceCatalogueService.getAllServices());
            model.addAttribute("step", 1);
            return "application/wizard";
        }
        dto.setCreatorUserId(principal.getUserId());
        ApplicationDTO saved = applicationService.create(dto);
        ra.addFlashAttribute("success",
                "Application " + saved.getApplicationNumber() + " created. Please upload your documents.");
        return "redirect:/applications/" + saved.getApplicationId() + "/documents";
    }

    // ── WIZARD STEP 2: Document upload ────────────────────────────────────────

    @GetMapping("/{id}/documents")
    public String documentsStep(@PathVariable Long id, Model model) {
        model.addAttribute("application", applicationService.findById(id));
        model.addAttribute("step",        2);
        return "application/wizard";
    }

    @PostMapping("/{id}/documents")
    public String uploadDocument(@PathVariable Long id,
                                 @RequestParam("file")      MultipartFile file,
                                 @RequestParam("fieldName") String fieldName,
                                 RedirectAttributes ra) {
        applicationService.uploadAttachment(id, file, fieldName);
        ra.addFlashAttribute("success", "Document '" + file.getOriginalFilename() + "' uploaded.");
        return "redirect:/applications/" + id + "/documents";
    }

    @PostMapping("/{id}/documents/{attachmentId}/delete")
    public String deleteDocument(@PathVariable Long id,
                                 @PathVariable Long attachmentId,
                                 RedirectAttributes ra) {
        applicationService.deleteAttachment(id, attachmentId);
        ra.addFlashAttribute("success", "Document removed.");
        return "redirect:/applications/" + id + "/documents";
    }

    // ── WIZARD STEP 3: Review & submit ────────────────────────────────────────

    @GetMapping("/{id}/review")
    public String reviewStep(@PathVariable Long id, Model model) {
        model.addAttribute("application", applicationService.findById(id));
        model.addAttribute("step",        3);
        return "application/wizard";
    }

    @PostMapping("/{id}/submit")
    public String submit(@PathVariable Long id, RedirectAttributes ra) {
        ApplicationDTO submitted = applicationService.submit(id);
        ra.addFlashAttribute("success",
                "Application submitted successfully. An invoice has been generated — please proceed to payment.");
        return "redirect:/applications/" + submitted.getApplicationId();
    }

    // ── DETAIL VIEW ───────────────────────────────────────────────────────────

    @GetMapping("/{id}/edit")
    public String detail(@PathVariable Long id, Model model) {
        ApplicationDTO app = applicationService.findById(id);

        // ✅ Use correct attribute name as in template
        model.addAttribute("applicationObject", app);
        model.addAttribute("isNew", false);

        // Populate all required collections
        model.addAttribute("services", serviceCatalogueService.getAllServices());
        model.addAttribute("documents", attachmentRepository.findByApplication_ApplicationId(id));
        model.addAttribute("invoices", invoiceService.findAllForApplication(id));
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("certificates", certificateService.findByApplicationId(id));
        model.addAttribute("licenses", licenseService.findByApplicationId(id));
        model.addAttribute("auditLogs", Collections.emptyList());


        ApplicationPanelAssessmentDto assessmentDto = new ApplicationPanelAssessmentDto();
        assessmentDto.setApplicationId(id);
        model.addAttribute("assessmentDto", assessmentDto);

        return "workflow/application-form_edit";
    }

    // ── STAFF ACTIONS ─────────────────────────────────────────────────────────

    @PostMapping("/{id}/assign-review")
    //@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public String assignToReview(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 RedirectAttributes ra) {
        applicationService.assignToReview(id, principal.getUserId());
        ra.addFlashAttribute("success", "Application moved to review queue.");
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/approve")
    //@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public String approve(@PathVariable Long id,
                          @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes ra) {
        applicationService.approve(id, principal.getUserId());
        ra.addFlashAttribute("success",
                "Application approved. Registration number and certificate will be generated.");
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/reject")
    //@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public String reject(@PathVariable Long id,
                         @RequestParam String reason,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes ra) {
        applicationService.reject(id, principal.getUserId(), reason);
        ra.addFlashAttribute("warning", "Application rejected.");
        return "redirect:/applications/" + id;
    }


    @PostMapping("/{id}/return")
    //@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public String returnForRevision(@PathVariable Long id,
                                    @RequestParam String notes,
                                    @AuthenticationPrincipal CustomUserDetails principal,
                                    RedirectAttributes ra) {
        applicationService.returnForRevision(id, principal.getUserId(), notes);
        ra.addFlashAttribute("warning", "Application returned to applicant for revision.");
        return "redirect:/applications/" + id;
    }


    ///  End of the road +++++++++++++++++++++++++++

//
//    // ----------------------------------------------------------------------
//    // 2. CREATE (Show Form and Handle Submission)
//    // ----------------------------------------------------------------------
//
//    @GetMapping({"/new", "/{id}"})
//    public String showForm(@PathVariable(required = false) Long id,
//                           Model model,
//                           @PageableDefault(size = 100) Pageable pageable,
//                           RedirectAttributes redirect) {
//        log.debug("Showing application form: {}", id == null ? "new" : "edit id=" + id);
//
//        ApplicationDTO application;
//        boolean isNew = (id == null);
//
//        if (isNew) {
//            application = new ApplicationDTO();
//            application.setStatus(Application.ApplicationStatus.SUBMITTED);
//            // Critical: initialize nested project so th:field="*{project.xxx}" doesn't NPE
//            application.setProjects(List.of(new ProjectDTO()));
//
//            model.addAttribute("pageTitle", "New Application Request");
//            model.addAttribute("submitButtonText", "Create Application");
//        } else {
//            try {
//                application = applicationService.getApplicationById(id);
//                // Safety: ensure project exists even in edit mode (fallback)
//                if (application.getProjects() == null) {
//                    application.setProjects(List.of(new ProjectDTO()));
//                }
//                model.addAttribute("pageTitle", "Update Application #" + id);
//                model.addAttribute("submitButtonText", "Save Changes");
//            } catch (Exception e) {
//                log.warn("Application not found: {}", id, e);
//                redirect.addFlashAttribute("error", "Application not found.");
//                return "redirect:/workflows/applications";
//            }
//        }
//
//        // Common attributes
//        model.addAttribute("applicationObject", application);
//        model.addAttribute("isNew", isNew);
//        model.addAttribute("menuGroup", "REGISTRATION");
//
//        // Remove this line — it's not needed and can confuse developers
//        // model.addAttribute("project", new ProjectDTO());
//
//        model.addAttribute("regions", regionService.findAllRegions());
//        model.addAttribute("services", serviceRepository.findAll());
//        model.addAttribute("processes", processRepository.findAll());
//
//        // Optional: load extra data for edit mode
//        if (!isNew) {
//
//            model.addAttribute("documents", application);
//            model.addAttribute("invoices", application);
//
//        }
//
//        return "workflow/application-form";
//    }
//
//    /**
//     * Unified POST: creates new or updates existing
//     */
//    @PostMapping(value = {"/new", "/{applicationId}"})
//    public String saveOrUpdate(
//            @PathVariable(required = false) Long applicationId,
//            @ModelAttribute("applicationObject") ApplicationDTO dto,
//            BindingResult bindingResult,
//            @RequestParam(value = "projectContractFile", required = false) MultipartFile projectContractFile,
//            @RequestParam(value = "projectAffidavitFile", required = false) MultipartFile projectAffidavitFile,
//            RedirectAttributes redirectAttributes,
//            Authentication authentication,
//            Model model) {
//
//        boolean isNew = (applicationId == null);
//
//        if (authentication == null || !authentication.isAuthenticated()) {
//            log.error("Unauthenticated access attempt");
//            return "redirect:/login";
//        }
//
//        String currentEmail = authentication.getName();
//        User currentUser = userRepository.findByEmail(currentEmail)
//                .orElseThrow(() -> new ResourceNotFoundException("User", "email", currentEmail));
//
//        if (bindingResult.hasErrors()) {
//            model.addAttribute("isNew", isNew);
//            model.addAttribute("pageTitle", isNew ? "New Application Request" : "Update Application #" + applicationId);
//            model.addAttribute("submitButtonText", isNew ? "Create Application" : "Save Changes");
//            model.addAttribute("services", serviceCatalogueService.getAllServices());
//            model.addAttribute("processes", processRepository.findAll());
//            model.addAttribute("menuGroup", "REGISTRATION");
//            return "workflow/application-form";
//        }
//
//        try {
//            //log.info("Saving application: {}", applicationId);
//            if (!isNew && dto.getApplicationId() != null) {
//                return "redirect:/workflows/applications/";
//            }
//
//            //log.info("Processing NEW Application | Service ID: {}", dto.getServiceId());
//
//            Service service = serviceRepository.findById(dto.getServiceId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Service", "id", dto.getServiceId()));
//
//            Application application = buildBaseApplication(service, currentUser);
//            calculateFee(application, service, dto);
//
//            //log.info("Going into the application service - initiateRegistrationWorkflow: with a service name {}", service.getName());
//            applicationService.initiateRegistrationWorkflow(
//                    application,
//                    fileUtility.extractFileDetails(projectContractFile, projectAffidavitFile),
//                    currentUser
//            );
//
//            redirectAttributes.addFlashAttribute("success", "Application created successfully!");
//            return "redirect:/workflows/applications";
//
//        } catch (Exception e) {
//            log.error("Error saving application", e);
//            redirectAttributes.addFlashAttribute("error", "Failed to save: " + e.getMessage());
//            return "redirect:/workflows/applications" + (isNew ? "/new" : "/" + applicationId);
//        }
//    }
//
//    private Application buildBaseApplication(Service service, User currentUser) {
//        //log.info("Building application object for service: {}", service.getName());
//        Application application = new Application();
//        application.setService(service);
//        application.setStatus(Application.ApplicationStatus.SUBMITTED);
//        application.setCreatorUser(currentUser);
//        application.setUpdatedAt(LocalDateTime.now());
//        application.setDateSubmitted(LocalDateTime.now());
//        return application;
//    }
//
//    private void calculateFee(Application application, Service service, ApplicationDTO dto) {
//        //log.info("Calculating fee for application: {}", application.getService().getName());
//        String serviceName = service.getName().toUpperCase();
//
//        if (serviceName.contains("PROFESSIONAL FEE - SCHEME/TP DRAWINGS")) {
//            handleProfessionalFee(application, service, dto);
//            return;
//        }
//
//        if (serviceName.contains("CHANGE OF LAND USE")
//                || serviceName.contains("ANNUAL SUBSCRIPTION")
//                || serviceName.contains("ANNUAL GENERAL MEETING")) {
//
//            application.setTotalAmountTZS(service.getFeeStructure().getAmountTZS());
//            //log.info("Standard fee applied for service: {}", serviceName);
//            return;
//        }
//
//        //log.info("No specific fee rule matched. Default handling applied.");
//    }
//
//    private void handleProfessionalFee(Application application, Service service, ApplicationDTO dto) {
//        //log.info("Calculating professional fee for application: {}", application);
//        if (dto.getProjects().iterator().next() == null) return;
//        String scheme = dto.getScheme();
//        BigDecimal value = dto.getValue();
//
//        if (scheme == null || value == null) {
//            throw new IllegalArgumentException("Project scheme and value are required.");
//        }
//
//        if (scheme.contains(Project.SchemeType.DETAILED_PLANNING_SCHEME.name())) {
//            log.info("Project scheme is DETAILED_PLANNING_SCHEME === ##### === " + value);
//            ProjectFee fee = projectFee.findByValueAndStatus(value, ProjectFee.Status.ACTIVE)
//                    .orElseThrow(() ->
//                            new IllegalArgumentException("No active fee bracket for value: " + value));
//
//            BigDecimal totalAmount = BigDecimal.valueOf(fee.getRate()).multiply(value);
//
//            application.setTotalAmountTZS(totalAmount);
//            application.setApplicationTypeId(Application.ApplicationType.NEW.name());
//
//            application.setSupervisorName(dto.getSupervisorPhone());
//            application.setSupervisorPhone(dto.getSupervisorPhone());
//            application.setScheme(dto.getScheme());
//            application.setValue(dto.getValue());
//            application.setSchemeNumber(dto.getSchemeNumber());
//            application.setValue(dto.getValue());
//            application.setStreetId(dto.getStreetId());
//            log.info("the ID is ", dto.getStreetId());
//            log.info("The street ID is ", dto.getStreetId());
//            application.setStreetName(dto.getStreetName());
//
//            //log.info("Detailed Planning Scheme fee calculated: {}", totalAmount);
//            return;
//        }
//
//        if (scheme.contains(Project.SchemeType.GENERAL_SCHEME.name())) {
//            application.setTotalAmountTZS(service.getFeeStructure().getAmountTZS());
//            //log.info("General Scheme fee applied");
//        }
//    }
//
//    @PostMapping
//    public String createApplication(@ModelAttribute("application") ApplicationDTO applicationDTO, RedirectAttributes redirectAttributes) {
//        //log.info("Handling creation POST for application type: {}", applicationDTO.getApplicationId());
//        try {
//            //applicationService.createApplication(applicationDTO);
//            redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully.");
//            return "redirect:/workflows/applications";
//        } catch (Exception e) {
//            //log.error("Application creation failed: {}", e.getMessage());
//            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
//            return "redirect:/workflows/applications/new";
//        }
//    }
//
//    // ----------------------------------------------------------------------
//    // 3. UPDATE (Show Form and Handle Submission)
//    // ----------------------------------------------------------------------
//
//    @GetMapping("/{applicationId}/edit")
//    public String showEditForm(
//            @PathVariable("applicationId") Long applicationId,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "20") int size,
//            @RequestParam(defaultValue = "name") String sortField,
//            @RequestParam(defaultValue = "ASC") String sortDir,
//            Model model,
//            RedirectAttributes redirectAttributes) {
//
//        try {
//            // 1. Load the full application DTO
//            ApplicationDTO application = applicationService.getApplicationById(applicationId);
//
//            if (application == null) {
//                log.error("applicationService returned NULL for ID {}", applicationId);
//                throw new ResourceNotFoundException("Application", "id", applicationId);
//            }
//
//            // 2. Metadata and UI State
//            // Pointing to the new specific edit template
//            model.addAttribute("isNew", false);
//            model.addAttribute("applicationObject", application);
//            model.addAttribute("hasInvoice", application.getInvoices() != null);
//            model.addAttribute("invoiceStatus", application.getInvoices() != null
//                    ? application.getInvoices().getFirst().getStatus() : "No Invoice");
//
//            // 3. Load paginated services (Service Catalogue)
//            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
//            Pageable pageable = PageRequest.of(page, size, sort);
//            Page<Service> servicesPage = serviceCatalogueService.getServices(pageable);
//
//            model.addAttribute("services", servicesPage.getContent());
//            model.addAttribute("applicationStatuses", Application.ApplicationStatus.values());
//            model.addAttribute("applicationTypes", Application.ApplicationType.values());
//
//            // Pagination metadata
//            model.addAttribute("currentPage", servicesPage.getNumber());
//            model.addAttribute("totalPages", servicesPage.getTotalPages());
//            model.addAttribute("sortField", sortField);
//            model.addAttribute("sortDir", sortDir);
//
//            // 4. Load documents & invoices associated with this application
//            List<AttachmentDTO> documents = attachmentRepository.findByApplication_ApplicationId(application.getApplicationId())
//                    .stream()
//                    .filter(doc -> doc.getType() == Attachment.AttachmentType.REQUIREMENT)
//                    .map(attachmentMapper::toDTO)
//                    .toList();
//            log.info("the documents size is ====================, {}", documents.size());
//            model.addAttribute("documents", documents);
//
//            List<InvoiceDTO> invoices = invoiceMapper.toDTOList(
//                    invoiceRepository.findByApplicationApplicationId(application.getApplicationId()));
//            model.addAttribute("invoices", invoices);
//
//            // 5. Load Assessment/Approval Comments
//            Optional<ApplicationApproval> currentApproval = applicationApprovalRepository
//                    .findByApplicationApplicationIdAndIsCurrentTrue(application.getApplicationId());
//
//            model.addAttribute("currentApproval", currentApproval.orElse(null));
//            model.addAttribute("comments", currentApproval.map(ApplicationApproval::getComments)
//                    .orElse("No active comments provided by the assessor."));
//
//            log.info("Edit form loaded successfully for application ID: {}", applicationId);
//
//            SurveyorDTO surveyor  =  surveyorService.getSurveyorByUserId(application.getCreatorUserId());
//            UserDTO user = application.getCreatorUser();
//
//            CertificateDTO certificateDTO = new CertificateDTO();
//            LicenseDTO licenseDTO = new LicenseDTO();
//
//            String appStatus =  application.getStatus().name();
//            String inStatus = Application.ApplicationStatus.APPROVED.toString();
//
//            if (appStatus.compareToIgnoreCase(inStatus) == 0 &&
//                    (application.getProcessName().equals("INDIVIDUAL_REGISTRATION") ||
//                            application.getProcessName().equals("FIRM_REGISTRATION"))) {
//
//                licenseDTO = licenseService
//                        .loadByApplicationAndSurveyor(applicationId, surveyor.getSurveyorId())
//                        .map(licenseMapper::toDto)
//                        .orElse(new LicenseDTO());
//                log.info("licenseDTO: {}", licenseDTO.getLicenseId());
//
//                certificateDTO = certificateService
//                        .loadByApplicationAndSurveyor(applicationId, surveyor.getSurveyorId())
//                        .map(certificateMapper::toDto)
//                        .orElse(new CertificateDTO());
//                log.info("certificateDTO: {}", certificateDTO.getCertificateId());
//            }
//
//            // Always runs regardless of the if/else
//            model.addAttribute("licenses", licenseDTO);
//            model.addAttribute("certificates", certificateDTO);
//
//            model.addAttribute("assessmentDto", new ApplicationPanelAssessmentDto());
//
//            // UPDATED: Now points to the specific edit template
//            return "workflow/application-form_edit";
//        } catch (ResourceNotFoundException e) {
//            log.warn("Application not found for ID: {}", applicationId);
//            redirectAttributes.addFlashAttribute("errorMessage", "Application not found.");
//            return "redirect:/workflows/applications";
//        }
//        catch (Throwable e) {
//            log.error("Error loading edit form: {}", e.getMessage());
//            redirectAttributes.addFlashAttribute("errorMessage", "An error occurred while loading the application.");
//            return "redirect:/workflows/applications";
//        }
//    }
//    // ----------------------------------------------------------------------
//    // 4. DELETE (Soft Delete via GET link)
//    // ----------------------------------------------------------------------
//
//    @PostMapping(value = "/edit/{id}")
//    public String updateApplication(@PathVariable("id") Long applicationId, @ModelAttribute("application") ApplicationDTO applicationDTO, RedirectAttributes redirectAttributes) {
//        log.info("Handling update POST for application ID: {}", applicationId);
//        try {
//            applicationService.updateApplication(applicationId, applicationDTO);
//            redirectAttributes.addFlashAttribute("successMessage", "Application status updated successfully.");
//            return "redirect:/workflows/applications";
//        } catch (Exception e) {
//            log.error("Application update failed: {}", e.getMessage());
//            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
//            return "redirect:/workflows/applications/" + applicationId + "/edit";
//        }
//    }
//
//
//    // ----------------------------------------------------------------------
//    // 4. DELETE (Soft Delete via GET link)
//    // ----------------------------------------------------------------------
//
//    @GetMapping("/{id}/delete")
//    public String deleteApplication(@PathVariable("id") Long applicationId, RedirectAttributes redirectAttributes) {
//        log.warn("Handling soft delete request for application ID: {}", applicationId);
//        try {
//            applicationService.deleteApplication(applicationId);
//            redirectAttributes.addFlashAttribute("successMessage", "Application successfully withdrawn.");
//        } catch (ResourceNotFoundException e) {
//            redirectAttributes.addFlashAttribute("errorMessage", "Application not found for withdrawal.");
//        }
//        return "redirect:/workflows/applications";
//    }
//
//    @PostMapping("/{id}/upload")
//    public String uploadDocument(@PathVariable("id") Long applicationId, RedirectAttributes redirectAttributes){
//        return "redirect:/workflows/applications";
//    }
//
//    @PostMapping("/{id}/payments")
//    public String updatePayment(@PathVariable("id") Long applicationId, RedirectAttributes redirectAttributes){
//        return "redirect:/workflows/applications";
//    }
//
//    @PostMapping("/assessments/{applicationId}")
//    public String scheduleAssessment(@PathVariable Long applicationId,
//                                     @ModelAttribute("assessmentDto") ApplicationPanelAssessmentDto assessmentDto,
//                                     BindingResult bindingResult,
//                                     RedirectAttributes redirectAttributes) {
//        if (bindingResult.hasErrors()) {
//            redirectAttributes.addFlashAttribute("error", "Invalid assessment date.");
//            return "redirect:/workflows/applications/" ;
//        }
//        //applicationPanelAssessmentRepository.save(assessmentDto);
//        redirectAttributes.addFlashAttribute("success", "Interview scheduled successfully.");
//        return "redirect:/workflows/applications/";
//    }
//
//    @PostMapping(value = "/{action}/{applicationId}",
//            params = "actionComments")
//    public String processApplicationAction(@PathVariable String action,
//                                           @PathVariable Long applicationId,
//                                           @RequestParam String actionComments,
//                                           RedirectAttributes ra) {
//
//        log.info("Processing {} request for application ID: {}", action, applicationId);
//
//        // Convert string action to Enum safely
//        Application.ApplicationStatus status = action.equalsIgnoreCase("approve")
//                ? Application.ApplicationStatus.APPROVED
//                : Application.ApplicationStatus.REJECTED;
//
//        try {
//            applicationService.processDecision(applicationId, status, actionComments);
//            ra.addFlashAttribute("message", "Application #" + applicationId + " has been " + status.name().toLowerCase() + ".");
//        } catch (Exception e) {
//            log.error("Failed to process application action", e);
//            ra.addFlashAttribute("error", "Could not update application status.");
//        }
//
//        return "redirect:/workflows/applications";
//    }
//
//    public Map<String, FileDetail> extractFileDetails(MultipartFile projectContractFile, MultipartFile projectAffidavitFile) {
//        Map<String, FileDetail> fileDetails = new HashMap<>();
//
//        // Process contract file if present
//        if (projectContractFile != null && !projectContractFile.isEmpty()) {
//            fileDetails.put("projectContractFile", createFileDetail(projectContractFile, "projectContractFile"));
//        }
//
//        // Process affidavit file if present
//        if (projectAffidavitFile != null && !projectAffidavitFile.isEmpty()) {
//            fileDetails.put("projectAffidavitFile", createFileDetail(projectAffidavitFile, "projectAffidavitFile"));
//        }
//
//        return fileDetails;
//    }
//
//    /**
//     * Helper method to create a FileDetail from a MultipartFile.
//     *
//     * @param file     The MultipartFile to extract details from
//     * @param paramName The parameter name (for identification)
//     * @return FileDetail object
//     */
//    private FileDetail createFileDetail(MultipartFile file, String paramName) {
//        return new FileDetail(
//                paramName,
//                file.getOriginalFilename(),
//                file.getContentType(),
//                file.getSize(),
//                file.getName() // Spring's internal name
//        );
//    }
//
//    /**
//     * Simple record class to hold file details.
//     */
//    public record FileDetail(
//            String parameterName,
//            String originalFilename,
//            String contentType,
//            long sizeInBytes,
//            String internalName
//    ) {
//        // Optional: Override toString for logging/debugging
//        @Override
//        public String toString() {
//            return "FileDetail{" +
//                    "parameterName='" + parameterName + '\'' +
//                    ", originalFilename='" + originalFilename + '\'' +
//                    ", contentType='" + contentType + '\'' +
//                    ", sizeInBytes=" + sizeInBytes +
//                    ", internalName='" + internalName + '\'' +
//                    '}';
//        }
//    }
}