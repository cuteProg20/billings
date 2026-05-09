package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.SurveyorDTO;
import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.mapper.SurveyorMapper;
import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.actor.service.SurveyorService;
import com.samwel.srlis.actor.utils.NetworkUtils;
import com.samwel.srlis.compliance.entity.AuditLog;
import com.samwel.srlis.compliance.service.AuditLogService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.metadata.repository.OfficeRepository;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import com.samwel.srlis.workflow.mapper.ApplicationMapper;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import com.samwel.srlis.workflow.repository.AttachmentRepository;
import com.samwel.srlis.workflow.repository.ServiceRepository;
import com.samwel.srlis.workflow.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class SurveyorServiceImpl implements SurveyorService {

    private final SurveyorRepository surveyorRepository;
    private final UserRepository userRepository;
    private final SurveyorMapper surveyorMapper;
    private final OfficeRepository officeRepository;
    private final ApplicationRepository applicationRepository;
    private final ServiceRepository serviceRepository;
    private final ApplicationMapper applicationMapper;
    private final AttachmentRepository attachmentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ApplicationService applicationService;
    private final AuditLogService auditLogService;

    private static final String RESOURCE_NAME = "Surveyor";
    private static final String CACHE_NAME = "surveyorCache";

    // Inject upload directory from application.properties
    @Value("${file.upload-dir:uploads/srlis_files}")
    private String uploadDir;

    // Initialized once at startup
    private Path rootLocation;

    // ====================================================================
    // Post-construct initialization for file storage
    // ====================================================================
    @jakarta.annotation.PostConstruct
    private void initStorage() {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.rootLocation);
            log.info("File storage directory initialized at: {}", this.rootLocation);
        } catch (IOException e) {
            log.error("CRITICAL: Failed to create storage directory: {}", this.rootLocation, e);
            throw new RuntimeException("Could not initialize file storage", e);
        }
    }


    @Override
    @Transactional
    public SurveyorDTO registerSurveyor(Surveyor surveyor, Map<String, MultipartFile> fileMap, User currentUser, boolean isAvailable, Surveyor savedSurveyor) {
        log.info("Initiating registration for: {}", currentUser.getEmail());

        // 1. Logic for Category & Nationality Normalization
        Surveyor saved = new Surveyor();

        if (!isAvailable) {
            normalizeSurveyorData(surveyor);
            surveyor.setUser(currentUser);
            // 2. Persist Identity
            saved = surveyorRepository.save(surveyor);
        }

        //Audit log
        auditLogService.record(AuditLog.AuditAction.CREATE, RESOURCE_NAME, saved.getSurveyorId().toString(), currentUser.getEmail(), currentUser.getUserId(), NetworkUtils.getClientIp());

        // 3. Delegate complex workflow (Files, Apps, Invoices) to ApplicationService
        applicationService.initiateRegistrationSurveyorWorkflow(
                Optional.ofNullable(savedSurveyor).orElse(surveyor),
                fileMap,
                currentUser
        );
        return surveyorMapper.toDTO(savedSurveyor);
    }

    /**
     * @param surveyorId
     * @return
     */
    @Override
    public Optional<Surveyor> getBySurveyorId(Long surveyorId) {
        return surveyorRepository.findSurveyorBySurveyorId(surveyorId);
    }

    private void normalizeSurveyorData(Surveyor s) {
        s.setCreatedAt(LocalDateTime.now());
        s.setUpdatedAt(LocalDateTime.now());
        s.setEntityType(Surveyor.EntityType.INDIVIDUAL);
        if (Surveyor.EntityType.FIRM.equals(s.getEntityType())) {
            s.setCategory(Surveyor.Category.FIRM);
        }

        s.setNationality(s.getCategory() == Surveyor.Category.FOREIGNER ?
                Surveyor.Nationality.FOREIGN : Surveyor.Nationality.LOCAL);
    }

    private void normalizeSurveyorIdentity(Surveyor s) {
        s.setCreatedAt(LocalDateTime.now());
        if (Surveyor.EntityType.FIRM.equals(s.getEntityType())) {
            s.setCategory(Surveyor.Category.FIRM);
        }
        s.setNationality(s.getCategory() == Surveyor.Category.FOREIGNER ?
                Surveyor.Nationality.FOREIGN : Surveyor.Nationality.LOCAL);
    }

    private void assignSurveyorMetadata(Surveyor surveyor) {
        surveyor.setCreatedAt(LocalDateTime.now());
        surveyor.setUpdatedAt(LocalDateTime.now());

        if (Surveyor.EntityType.FIRM.equals(surveyor.getEntityType())) {
            surveyor.setCategory(Surveyor.Category.FIRM);
            surveyor.setNationality(Surveyor.Nationality.LOCAL);
        } else {
            surveyor.setNationality(surveyor.getCategory() == Surveyor.Category.FOREIGNER
                    ? Surveyor.Nationality.FOREIGN
                    : Surveyor.Nationality.LOCAL);
        }
    }

    private Attachment storeFileAndCreateAttachment(MultipartFile file, String fieldName, Application application) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String uniqueFileName = UUID.randomUUID() + "_" + originalFilename;
        Path targetPath = this.rootLocation.resolve(uniqueFileName);

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        return Attachment.builder()
                .fileName(originalFilename)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .filePath(targetPath.toString())
                .fieldName(fieldName)
                .application(application)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ====================================================================
    // 2. READ OPERATIONS (WITH CACHING)
    // ====================================================================

    @Override
    @Transactional(readOnly = true)
    public Page<SurveyorDTO> getSurveyors(String searchTerm, Pageable pageable) {
        log.info("Fetching surveyor list. SearchTerm: {}", searchTerm);
        Page<Surveyor> surveyorPage = (searchTerm != null && !searchTerm.trim().isEmpty())
                ? surveyorRepository.searchByNin(searchTerm, pageable)
                : surveyorRepository.findAll(pageable);

        List<SurveyorDTO> filtered = surveyorPage.getContent().stream()
                .map(surveyorMapper::toDTO)
                .filter(dto -> dto.getRegistrationNumber() != null
                        && !dto.getRegistrationNumber().trim().isEmpty())
                .collect(Collectors.toList());

        return new PageImpl<>(filtered, pageable, surveyorPage.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CACHE_NAME, key = "#surveyorId")
    public SurveyorDTO getSurveyorBySurveyorId(Long surveyorId) {
        return surveyorRepository.findById(surveyorId)
                .map(surveyorMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", surveyorId));
    }

    @Override
    @Transactional(readOnly = true)
    public SurveyorDTO getSurveyorByUserId(Long userId) {
        return surveyorRepository.findByUser_UserId(userId)
                .map(surveyorMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "UserId", userId));
    }

    // ====================================================================
    // 3. UPDATE & DELETE OPERATIONS
    // ====================================================================

    @Override
    @Transactional
    @CachePut(value = CACHE_NAME, key = "#surveyorId")
    public SurveyorDTO updateSurveyor(Long surveyorId, SurveyorDTO surveyorDTO) {
        Surveyor existing = surveyorRepository.findById(surveyorId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", surveyorId));

        surveyorMapper.updateFromDTO(surveyorDTO, existing);
        existing.setUpdatedAt(LocalDateTime.now());

        return surveyorMapper.toDTO(surveyorRepository.save(existing));
    }

    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public void deleteSurveyor(Long userId) {
        Surveyor surveyor = surveyorRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "UserId", userId));

        surveyor.setDeletedAt(LocalDateTime.now());
        surveyorRepository.save(surveyor);
    }

    @Override
    public boolean isActiveApplicant(Surveyor surveyor) {
        if (surveyor == null) {
            return false;
        }
        return surveyor.getStatus() == Surveyor.SurveyorStatus.ACTIVE;
    }

    /**
     * @return
     */
    @Override
    public List<SurveyorDTO> getAllSurveyors() {
       return  surveyorMapper.toDTOList(surveyorRepository.findAll());
    }
}