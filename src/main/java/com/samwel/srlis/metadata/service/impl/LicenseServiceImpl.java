package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.compliance.service.AuditLogService;
import com.samwel.srlis.metadata.dto.LicenseDTO;
import com.samwel.srlis.metadata.entity.License;
import com.samwel.srlis.metadata.entity.NumberSequence;
import com.samwel.srlis.metadata.mapper.LicenseMapper;
import com.samwel.srlis.metadata.repository.LicenseRepository;
import com.samwel.srlis.metadata.repository.NumberSequenceRepository;
import com.samwel.srlis.metadata.service.LicenseService;
import com.samwel.srlis.metadata.service.NumberSequenceService;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LicenseServiceImpl implements LicenseService {

    private final LicenseRepository licenseRepository;
    private final LicenseMapper licenseMapper;
    private final ApplicationRepository applicationRepository;
    private final NumberSequenceService numberSequenceService;
    private final NumberSequenceRepository numberSequenceRepository;
    private final AuditLogService auditLogService;

    @Override
    public LicenseDTO issueLicense(Surveyor surveyor, Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() != Application.ApplicationStatus.APPROVED) {
            throw new RuntimeException("Cannot issue license for non-approved application");
        }

        if (licenseRepository.existsByApplication_ApplicationId(applicationId)) {   // add this method to repo if needed
            throw new RuntimeException("License already exists for this application");
        }

        NumberSequence.Category [] categories = NumberSequence.Category.values();
        NumberSequence.SequenceType category;

        // Step 1: Derive sequence type from surveyor's category
        NumberSequence.SequenceType type = switch (surveyor.getCategory()) {
            case CONSULTANT       -> NumberSequence.SequenceType.CONSULTING;
            case FULLY_REGISTERED -> NumberSequence.SequenceType.FULLY_REGISTERED;
            case GRADUATE         -> NumberSequence.SequenceType.GRADUATE;
            case TECHNICIAN       -> NumberSequence.SequenceType.TECHNICIAN;
            case FIRM             -> NumberSequence.SequenceType.SURVEYOR_FIRM;
            case STUDENT          -> NumberSequence.SequenceType.STUDENT;
            default -> throw new IllegalArgumentException(
                    "Unsupported surveyor category: " + surveyor.getCategory()
            );
        };

        // Step 2: Resolve category from nationality + firm status
        boolean isFirm = Surveyor.Category.FIRM.equals(surveyor.getCategory());

        NumberSequence.Category resolvedCategory = switch (surveyor.getNationality()) {
            case LOCAL   -> isFirm ? NumberSequence.Category.LOCAL_FIRM   : NumberSequence.Category.LOCAL_MEMBER;
            case FOREIGN -> isFirm ? NumberSequence.Category.FOREIGN_FIRM : NumberSequence.Category.FOREIGN_MEMBER;
            default -> throw new IllegalArgumentException(
                    "Unknown nationality: " + surveyor.getNationality()
            );
        };

        // Step 3: Single targeted lookup
        NumberSequence numberSequence = numberSequenceRepository
                .findBySequenceTypeAndCategory(type, resolvedCategory)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No sequence found for type=" + type + ", category=" + resolvedCategory
                ));

        NumberSequence numberSequenceAssigned = numberSequenceService.generateNextNumber(type.getLabel().toUpperCase().replace(" ", "_"), resolvedCategory.getLabel().toUpperCase().replace(" ", "_") );

        License license = License.builder()
                .surveyor(surveyor)
                .application(application)
                .numberSequence(numberSequenceAssigned)
                .licenseNumber(numberSequenceAssigned.getPrefix() + numberSequenceAssigned.getCurrentNumber())
                .createdAt(LocalDateTime.now())
                .issueDate(LocalDateTime.now())
                .boardApprovalDate(LocalDateTime.now())
                .renewalCount(LocalDateTime.now().plusYears(1).getDayOfYear())
                .revocationReason("pass for allocated a certificate")
                .expiryDate(LocalDateTime.now().plusYears(1))
                .status(License.LicenseStatus.ACTIVE)
                .build();

        License saved = licenseRepository.save(license);

        return licenseMapper.toDto(saved);
    }

    @Override
    public LicenseDTO getLicenseById(Long id) {
        License license = licenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("License not found"));
        return licenseMapper.toDto(license);
    }

    @Override
    public Optional<LicenseDTO> findByApplicationId(Long applicationId) {
        return licenseRepository.findByApplication_ApplicationId(applicationId)
                .map(licenseMapper::toDto);
    }

    @Override
    public Page<LicenseDTO> getLicenses(String search, Pageable pageable) {
        if (search != null && !search.trim().isEmpty()) {
            // TODO: enhance with Specification or @Query for real search
            return licenseRepository.findAll(pageable).map(licenseMapper::toDto);
        }
        return licenseRepository.findAll(pageable).map(licenseMapper::toDto);
    }

    @Override
    public List<LicenseDTO> getAllLicenses() {
        return licenseRepository.findAll().stream()
                .map(licenseMapper::toDto)
                .toList();
    }

    @Override
    public void revokeLicense(Long id) {
        License license = licenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("License not found"));

        license.setStatus(License.LicenseStatus.EXPIRED);   // or add REVOKED to enum
        licenseRepository.save(license);
    }
    // LicenseService.java
    public Optional<License> loadByApplicationAndSurveyor(Long applicationId, Long surveyorId) {
        return licenseRepository
                .findByApplication_ApplicationIdAndSurveyor_SurveyorId(applicationId, surveyorId);
    }
}