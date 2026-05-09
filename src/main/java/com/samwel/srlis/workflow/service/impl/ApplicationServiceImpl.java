package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.utils.FileService;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.finance.repository.InvoiceRepository;
import com.samwel.srlis.finance.service.ExchangeRateService;
import com.samwel.srlis.finance.service.InvoiceService;
import com.samwel.srlis.metadata.repository.StreetRepository;
import com.samwel.srlis.metadata.service.CertificateService;
import com.samwel.srlis.metadata.service.LicenseService;
import com.samwel.srlis.workflow.dto.ApplicationDTO;
import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;
import com.samwel.srlis.workflow.entity.*;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.workflow.entity.junction.ApplicationNotes;
import com.samwel.srlis.workflow.mapper.ApplicationMapper;
import com.samwel.srlis.workflow.mapper.junction.ApplicationApprovalMapper;
import com.samwel.srlis.workflow.repository.*;
import com.samwel.srlis.workflow.service.ApplicationService;
import com.samwel.srlis.workflow.utils.ApplicationNumberHelper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final ApplicationApprovalRepository approvalRepository;
    private final AttachmentRepository attachmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final ApprovalStageRepository approvalStageRepository;
    private final ProjectRepository projectRepository;
    private final FileService fileService;
    private final ExchangeRateService exchangeRateService;
    private final ApplicationMapper applicationMapper;
    private final ApplicationApprovalMapper approvalMapper;
    private final ServiceRepository serviceRepository;
    private final ApplicationApprovalRepository applicationApprovalRepository;
    private final StreetRepository streetRepository;
    private final ApplicationNotesRepository applicationNotesRepository;
    private final SurveyorRepository surveyorRepository;
    private final LicenseService licenseService;
    private final CertificateService certificateService;

    private static final String RESOURCE_NAME = "Application";
    private final InvoiceService invoiceService;

    //@Value("${app.storage.attachments:uploads/attachments}")
    private String attachmentStoragePath;

    // ── CREATE ────────────────────────────────────────────────────────────────

    @Override
    public ApplicationDTO create(ApplicationDTO dto) {
        User creator = findUserOrThrow(dto.getCreatorUserId());

        com.samwel.srlis.workflow.entity.Service service =
                serviceRepository.findById(dto.getServiceId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Service not found: " + dto.getServiceId()));

        Application app = applicationMapper.toEntity(dto);
        app.setCreatorUser(creator);
        app.setService(service);
        app.setStatus(Application.ApplicationStatus.SUBMITTED);
        app.setPaymentStatus(Application.PaymentStatus.PENDING);
        app.setApplicationNumber(generateApplicationNumber());
        app.setBillable(true);

        Application saved = applicationRepository.save(app);
        log.info("Application created: {}", saved.getApplicationNumber());
        return enrichDTO(applicationMapper.toDTO(saved), creator);
    }

    // ── DRAFT SAVE ────────────────────────────────────────────────────────────

    @Override
    public ApplicationDTO saveDraft(Long applicationId, ApplicationDTO dto) {
        Application app = findApplicationOrThrow(applicationId);
        requireStatus(app, Application.ApplicationStatus.SUBMITTED, "save draft");
        applicationMapper.updateFromDTO(dto, app);
        return applicationMapper.toDTO(applicationRepository.save(app));
    }

    // ── SUBMIT ────────────────────────────────────────────────────────────────

    @Override
    public ApplicationDTO submit(Long applicationId) {
        Application app = findApplicationOrThrow(applicationId);
        requireStatus(app, Application.ApplicationStatus.SUBMITTED, "submit");

        if (app.getAttachments().isEmpty()) {
            throw new IllegalStateException(
                    "At least one document must be uploaded before submission.");
        }

        app.setSubmittedAt(LocalDateTime.now());
        app.setDateSubmitted(LocalDateTime.now());
        Application saved = applicationRepository.save(app);

        // Auto-generate invoice immediately on submission
        if (Boolean.TRUE.equals(saved.getBillable())) {
            invoiceService.generateForApplication(saved.getApplicationId());
            log.info("Invoice generated for application {}", saved.getApplicationNumber());
        }

        return applicationMapper.toDTO(saved);
    }

    // ── STAFF: ASSIGN TO REVIEW ───────────────────────────────────────────────

    @Override
    public ApplicationDTO assignToReview(Long applicationId, Long staffUserId) {
        Application app = findApplicationOrThrow(applicationId);

        if (app.getPaymentStatus() != Application.PaymentStatus.PAID
                && app.getPaymentStatus() != Application.PaymentStatus.WAIVED) {
            throw new IllegalStateException(
                    "Cannot assign to review — payment not settled for application "
                            + app.getApplicationNumber());
        }

        if (app.getStatus() != Application.ApplicationStatus.SUBMITTED) {
            throw new IllegalStateException(
                    "Application must be in SUBMITTED status to assign to review.");
        }

        app.setStatus(Application.ApplicationStatus.IN_PROGRESS);
        app.setCurrentStageName("Under Review");

        Application saved = applicationRepository.save(app);
        log.info("Application {} assigned to review by staff {}", saved.getApplicationNumber(), staffUserId);
        return applicationMapper.toDTO(saved);
    }

    // ── STAFF: APPROVE ────────────────────────────────────────────────────────

    @Override
    public ApplicationDTO approve(Long applicationId, Long staffUserId) {
        Application app = findApplicationOrThrow(applicationId);

        if (app.getStatus() != Application.ApplicationStatus.IN_PROGRESS
                && app.getStatus() != Application.ApplicationStatus.PAID_IN_PROGRESS) {
            throw new IllegalStateException(
                    "Application must be IN_PROGRESS or PAID_IN_PROGRESS to approve.");
        }

        app.setStatus(Application.ApplicationStatus.APPROVED);
        app.setCompletedAt(LocalDateTime.now());

        Application saved = applicationRepository.save(app);

        // Registration number, certificate PDF and email notifications are
        // fired by ApplicationApprovalEventListener — event-driven, not inline.
        log.info("Application {} approved by staff {}", saved.getApplicationNumber(), staffUserId);
        return applicationMapper.toDTO(saved);
    }

    // ── STAFF: REJECT ─────────────────────────────────────────────────────────

    @Override
    public ApplicationDTO reject(Long applicationId, Long staffUserId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason must not be empty.");
        }

        Application app = findApplicationOrThrow(applicationId);

        if (app.getStatus() != Application.ApplicationStatus.IN_PROGRESS
                && app.getStatus() != Application.ApplicationStatus.PAID_IN_PROGRESS) {
            throw new IllegalStateException("Application must be IN_PROGRESS to reject.");
        }

        app.setStatus(Application.ApplicationStatus.REJECTED);
        app.setCompletedAt(LocalDateTime.now());

        Application saved = applicationRepository.save(app);
        log.info("Application {} rejected by staff {}. Reason: {}",
                saved.getApplicationNumber(), staffUserId, reason);
        return applicationMapper.toDTO(saved);
    }

    // ── STAFF: RETURN FOR REVISION ────────────────────────────────────────────

    @Override
    public ApplicationDTO returnForRevision(Long applicationId, Long staffUserId, String notes) {
        Application app = findApplicationOrThrow(applicationId);
        app.setStatus(Application.ApplicationStatus.RETURNED_FOR_REVISION);
        app.setCurrentStageName("Returned – Awaiting Revision");
        Application saved = applicationRepository.save(app);
        log.info("Application {} returned for revision by staff {}", saved.getApplicationNumber(), staffUserId);
        return applicationMapper.toDTO(saved);
    }

    // ── READS ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ApplicationDTO findById(Long applicationId) {
        Application app = findApplicationOrThrow(applicationId);
        ApplicationDTO dto = applicationMapper.toDTO(app);
        enrichDTO(dto, app.getCreatorUser());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationDTO> findByUser(Long userId, Pageable pageable) {
        return applicationRepository
                .findByCreatorUser_UserId(userId, pageable)
                .map(a -> {
                    ApplicationDTO dto = applicationMapper.toDTO(a);
                    enrichDTO(dto, a.getCreatorUser());
                    return dto;
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationDTO> findByStatus(Application.ApplicationStatus status, Pageable pageable) {
        return applicationRepository
                .findByStatus(status, pageable)
                .map(applicationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationDTO> findPaidAwaitingReview() {
        return applicationRepository.findPaidAndAwaitingReview()
                .stream().map(applicationMapper::toDTO).toList();
    }

    // ── ATTACHMENTS ───────────────────────────────────────────────────────────

    @Override
    public ApplicationDTO uploadAttachment(Long applicationId, MultipartFile file, String fieldName) {
        Application app = findApplicationOrThrow(applicationId);

        String ext = getExtension(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + ext;
        Path dest = Paths.get(attachmentStoragePath, String.valueOf(applicationId), storedName);

        try {
            Files.createDirectories(dest.getParent());
            file.transferTo(dest.toFile());
        } catch (IOException e) {
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }

        Attachment attachment = Attachment.builder()
                .application(app)
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .filePath(dest.toString())
                .fileSize(file.getSize())
                .fieldName(fieldName)
                .type(Attachment.AttachmentType.REQUIREMENT)
                .verificationCheck(Attachment.VerificationCheck.PENDING)
                .build();

        attachmentRepository.save(attachment);
        log.info("Attachment '{}' uploaded to application {}", file.getOriginalFilename(), applicationId);
        return findById(applicationId);
    }

    @Override
    public void deleteAttachment(Long applicationId, Long attachmentId) {
        Application app = findApplicationOrThrow(applicationId);

        if (app.getStatus() != Application.ApplicationStatus.SUBMITTED) {
            throw new IllegalStateException(
                    "Attachments can only be removed while application is in SUBMITTED status.");
        }

        Attachment att = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found: " + attachmentId));

        try { Files.deleteIfExists(Paths.get(att.getFilePath())); } catch (IOException ignored) {}
        attachmentRepository.delete(att);
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private Application findApplicationOrThrow(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    private void requireStatus(Application app, Application.ApplicationStatus expected, String action) {
        if (app.getStatus() != expected) {
            throw new IllegalStateException(
                    "Cannot " + action + " — application status is: " + app.getStatus());
        }
    }

    private ApplicationDTO enrichDTO(ApplicationDTO dto, User user) {
        if (user != null) dto.setCreatorUserName(user.getFullNames());
        return dto;
    }

    private String generateApplicationNumber() {
        Long seq = applicationRepository.nextApplicationSequence();
        return "APP-%d-%06d".formatted(Year.now().getValue(), seq);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.'));
    }


    ///  - End of the new code


    // ========================================================================
    // 1. SURVEYOR → APPLICATION (old flow still supported)
    // ========================================================================
    @Override
    @Transactional
    public void initiateRegistrationSurveyorWorkflow(Surveyor surveyor, Map<String, MultipartFile> fileMap, User user) {
        log.info("Starting surveyor registration workflow → {}", surveyor.getCategory());

        String category = surveyor.getCategory().name();
        String serviceCategory = category.contains("_") ? category.split("_")[1] : category;

        log.info("The service category is {} === ", serviceCategory);

        Service service = serviceRepository.findByTwoTermsWithProcess("REGISTRATION",  serviceCategory)
                .orElseThrow(() -> new RuntimeException("Service config missing for category: " + serviceCategory));

        Application app = Application.builder()
                .applicationNumber(ApplicationNumberHelper.generate())
                .creatorUser(user)
                .service(service)
                .dateSubmitted(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .submittedAt(LocalDateTime.now())
                .applicationTypeId(Application.ApplicationType.NEW.toString())
                .status(Application.ApplicationStatus.SUBMITTED)
                .paymentStatus(Application.PaymentStatus.PENDING)
                .totalAmountTZS(service.getBaseFee())
                .submittedAt(LocalDateTime.now())
                .build();

        initiateRegistrationWorkflow(app, fileMap, user);   // ← delegate to general method
    }

    // ========================================================================
    // 2. GENERAL APPLICATION WORKFLOW (used by controller or any other flow)
    // ========================================================================

    @Transactional
    public void initiateRegistrationWorkflow(Application app, Map<String, MultipartFile> fileMap, User user) {
        //log.info("Initiating general workflow for application: {}", app.getService().getName());

        // ── 1. Prepare & Save Application ───────────────────────────────────
        app.setCreatorUser(user);
        app.setSubmittedAt(LocalDateTime.now());
        app.setUpdatedAt(LocalDateTime.now());
        app.setCreatedAt(LocalDateTime.now());
        app.setDateSubmitted(LocalDateTime.now());
        app.setApplicationNumber(ApplicationNumberHelper.generate());
        if (app.getStatus() == null) app.setStatus(Application.ApplicationStatus.SUBMITTED);
        if (app.getPaymentStatus() == null) app.setPaymentStatus(Application.PaymentStatus.PENDING);

        Application savedApp = applicationRepository.save(app);

        // ── 2. Attachments (if any) ────────────────────────────────────────
        if (fileMap != null && !fileMap.isEmpty()) {
            saveAttachments(fileMap, savedApp);
        }

        // ── 3. Get First Approval Stage ────────────────────────────────────
        ApprovalStage firstStage = approvalStageRepository
                .findByProcessProcessIdOrderBySequenceAsc(savedApp.getProcessId())
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No initial approval stage found for processId=" + savedApp.getProcessId()));

        // ── 4. Invoice (only if billable) ───────────────────────────────────
        if (Boolean.TRUE.equals(firstStage.getIsBillable())) {
            createInvoice(savedApp, user, firstStage);
        }

        // ── 5. Workflow History ────────────────────────────────────────────
        initializeWorkflow(savedApp, user, firstStage);

        // ── 6. Project (if applicable) ─────────────────────────────────────
        String schemeStr = (savedApp != null && savedApp.getScheme() != null) ? savedApp.getProjects().iterator().next().getScheme().getDisplayName().trim().replace("_", " ").toUpperCase() : "default";
        log.info("Scheme is === {}", schemeStr);
        boolean isProject = requiresProject(schemeStr);
        if (isProject) {
            createProjectForApplication(savedApp, user, app);
        }
    }

    /**
     * @param applicationId
     * @param applicationDTO
     */
    @Override
    public void update(Long applicationId, ApplicationDTO applicationDTO) {

    }

    // ========================================================================
    // HELPER METHODS (clean & reusable)
    // ========================================================================

    private void saveAttachments(Map<String, MultipartFile> fileMap, Application app) {
        fileMap.forEach((fieldName, file) -> {
            if (file != null && !file.isEmpty()) {
                Attachment attachment = null;
                try {
                    attachment = fileService.saveAttachment(file, fieldName, app);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                attachmentRepository.save(attachment);
            }
        });
    }

    private void createInvoice(Application app, User user, ApprovalStage first) {
        app.setCurrentStageName(first.getStageName());
        app.setCurrentApprovalLevel(first.getApprovalFLow());
        app.setCurrentSequence(first.getSequence());
        app.setBillable(true);
        app.setPaymentStatus(Application.PaymentStatus.PAID);
        app.setCreatedAt(LocalDateTime.now());
        applicationRepository.save(app);

        BigDecimal baseFee = app.getService().getBaseFee();
        if (baseFee == null || baseFee.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal rate = exchangeRateService.getCurrentRate();
        BigDecimal amountUSD = baseFee.divide(rate, 2, RoundingMode.HALF_UP);

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .application(app)
                .amountTZS(baseFee)
                .amountUSD(amountUSD)
                .exchangeRateUsed(rate)
                .createdAt(LocalDateTime.now())
                .status(Invoice.InvoiceStatus.ISSUED)
                .dueDate(LocalDateTime.now().plusDays(30))
                .build();

        invoiceRepository.save(invoice);
    }

    private void initializeWorkflow(Application app, User user, ApprovalStage first) {
        ApplicationApproval approval = ApplicationApproval.builder()
                .application(app)
                .approvalStage(first)
                .isCurrent(true)
                .createdAt(LocalDateTime.now())
                .action(ApplicationApproval.ApprovalAction.SUBMITTED)
                .approver(user)
                .comments(first.getApprovalFLow().toString())
                .actedAt(LocalDateTime.now())
                .createdBy(user.getEmail())
                .build();

        approvalRepository.save(approval);
    }

    private void createProjectForApplication(Application app, User user, Application appDTO) {
        //log.info("Adding project for application: {}", app.getApplicationId());
        Project project = Project.builder()
                .application(app)
                .name("Project for " + app.getApplicationNumber())
                .scheme(Project.SchemeType.valueOf(appDTO.getScheme()))
                .schemeNumber(appDTO.getSchemeNumber())
                .value(appDTO.getValue())
                .street(streetRepository.findById(appDTO.getStreetId()).orElse(null))
                .supervisorName(appDTO.getSupervisorName())
                .supervisorPhone(appDTO.getSupervisorPhone() != null ? appDTO.getSupervisorPhone() : "000-000-000")
                .createdAt(LocalDateTime.now())
                .build();

        projectRepository.save(project);
//        app.setProject(project);
//        applicationRepository.save(app);
        log.info("Added project for application: SAVED === {}", app.getApplicationId());
    }

    private boolean requiresProject(String serviceName) {
        return serviceName != null &&
                Project.SchemeType.DETAILED_PLANNING_SCHEME
                        .getDisplayName()
                        .equalsIgnoreCase(serviceName.trim());
    }

    private String generateInvoiceNumber() {
        String prefix = "INV-" + LocalDate.now().getYear();
        long next = invoiceRepository.countByInvoiceNumberStartingWith(prefix) + 1;
        return String.format("%s-%05d", prefix, next);
    }

    // ========================================================================
    // OTHER METHODS (unchanged)
    // ========================================================================

    private ApprovalStage getCurrentStage(Application app) {
        return approvalStageRepository.findByProcessProcessIdAndSequence(
                        app.getProcessId(), app.getCurrentSequence())
                .orElseThrow(() -> new RuntimeException("Stage config missing"));
    }

    public List<ApplicationApproval> getHistory(Long appId) {
        return approvalRepository.findByApplicationApplicationIdOrderByActedAtAsc(appId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationDTO> getApplications(String searchTerm, Pageable pageable) {
        //log.info("Fetching Applications. Search Term: '{}'", searchTerm);

        Page<Application> applicationPage;
        String term = searchTerm != null ? searchTerm : "";

        if (!term.trim().isEmpty()) {
            // Apply search filter across application fields and creator's NIN
            applicationPage = applicationRepository.findByApplicationTypeIdContainingIgnoreCaseOrStatusContainingIgnoreCaseOrCreatorUser_Nin(
                    term, term, term, pageable);
            //log.debug("Found {} results for search term '{}'", applicationPage.getTotalElements(), searchTerm);
        } else {
            applicationPage = applicationRepository.findAll(pageable);
            //log.debug("Found {} total applications (no search term)", applicationPage.getTotalElements());
        }

        return applicationPage.map(applicationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationDTO getApplicationById(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", applicationId));

        return applicationMapper.toDTO(application);
    }

    @Override
    @Transactional
    public ApplicationDTO updateApplication(Long applicationId, ApplicationDTO applicationDTO) {
        log.info("Updating application with id: {} === ", applicationId);
        Application existingApp = applicationRepository.findById(applicationId).orElseThrow();
        applicationMapper.updateFromDTO(applicationDTO, existingApp);
        Application save = applicationRepository.save(existingApp);
        return applicationMapper.toDTO(save);
    }

    /**
     * @param applicationDTO
     * @return
     */
    @Override
    public ApplicationDTO update(ApplicationDTO applicationDTO) {
        return applicationMapper.toDTO(applicationRepository.save(applicationMapper.toEntity(applicationDTO)));
    }

    @Override
    @Transactional
    public void deleteApplication(Long applicationId) {
        //log.warn("Soft deleting Application with ID: {}", applicationId);
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", applicationId));

        application.setDeletedAt(LocalDateTime.now());
        applicationRepository.save(application);
        //log.info("Application ID {} marked as deleted.", applicationId);
    }

    public List<ApplicationApprovalDTO> getApprovalHistory(Long applicationId) {
        List<ApplicationApproval> approvals = applicationApprovalRepository
                .findByApplicationApplicationIdOrderByActedAtAsc(applicationId);

        return approvals.stream()
                .map(approvalMapper::toDto)
                .toList();
    }

    public Long getCurrentApprovalId(Long applicationId) {
        return applicationApprovalRepository
                .findByApplicationApplicationIdAndIsCurrentTrue(applicationId)
                .map(ApplicationApproval::getId)
                .orElseThrow(() -> new IllegalStateException("No active approval stage for application: " + applicationId));
    }

    @Transactional
    public void processDecision(Long id, Application.ApplicationStatus status, String comments) {
        // 1. Update the application status
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found"));
        application.setStatus(status);

        switch (application.getService().getProcess().getName()) {
            case "INDIVIDUAL_REGISTRATION", "FIRM_REGISTRATION" -> {
                if (application.getStatus().equals(Application.ApplicationStatus.APPROVED)) {
                    User applicationCreatorUser = application.getCreatorUser();
                    log.info("Approving application with user name : {} === ", applicationCreatorUser.getEmail());
                    Surveyor surveyor = surveyorRepository.findByUser_UserId(applicationCreatorUser.getUserId()).orElseThrow(() ->
                            new IllegalStateException("No Surveyor linked to userId: " + applicationCreatorUser.getUserId())
                    );
                    surveyor.setRegistrationNumber(ApplicationNumberHelper.generate());
                    surveyor.setStatus(Surveyor.SurveyorStatus.ACTIVE);
                    surveyor.setUpdatedAt(LocalDateTime.now());
                    surveyorRepository.save(surveyor);

                    application.setStatus(Application.ApplicationStatus.APPROVED);
                    application.setCompletedAt(LocalDateTime.now());
                    applicationRepository.save(application);
                    //save license instance - there generate license
                    certificateService.generateCertificate(surveyor, application.getCreatorUser(), application.getApplicationId());
                    if (Surveyor.Category.FULLY_REGISTERED.equals(surveyor.getCategory())) {
                        licenseService.issueLicense(surveyor, application.getCreatorUser().getUserId(), application.getApplicationId());
                    }
                } else {
                    // 2. Create the note
                    ApplicationNotes note = new ApplicationNotes();
                    note.setApplication(application);
                    note.setComments(comments);
                    note.setAction(status.name());
                    note.setCreatedAt(LocalDateTime.now());
                    note.setUpdatedAt(LocalDateTime.now());
                    applicationNotesRepository.save(note);
                }
            }
            case "ANNUAL_GENERAL_MEETING" -> {
                log.info("Annual general meeting");
            }
            case "ANNUAL _SUBSCRIPTION_FEE" -> {
                log.info("ANNUAL _SUBSCRIPTION_FEE");
            }
            case "PROJECT_PROFESSIONAL_FEE" -> {
                log.info("PROJECT_PROFESSIONAL_FEE");
            }
            case "CONTINUING_PROFESSIONAL_DEVELOPMENT" -> {
                log.info("CONTINUING_PROFESSIONAL_DEVELOPMENT");
            }
        }
    }
}