package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.metadata.dto.CertificateDTO;
import com.samwel.srlis.metadata.entity.Certificate;
import com.samwel.srlis.metadata.entity.NumberSequence;
import com.samwel.srlis.metadata.mapper.CertificateMapper;
import com.samwel.srlis.metadata.repository.CertificateRepository;
import com.samwel.srlis.metadata.repository.NumberSequenceRepository;
import com.samwel.srlis.metadata.service.CertificateService;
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
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final CertificateMapper certificateMapper;
    private final ApplicationRepository applicationRepository;
    private final NumberSequenceService numberSequenceService;
    private final NumberSequenceRepository numberSequenceRepository;

    @Override
    public CertificateDTO generateCertificate(Surveyor  surveyor, User user, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));
        if (application.getStatus() != Application.ApplicationStatus.APPROVED) {
            throw new RuntimeException("Cannot generate certificate for non-approved application");
        }
        if (certificateRepository.existsByApplicationApplicationId(applicationId)) {
            throw new RuntimeException("Certificate already exists for this application");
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


        Certificate certificate = Certificate.builder()
                .application(application)
                .surveyor(surveyor)
                .numberSequence(numberSequenceAssigned)
                .certificateNumber(numberSequenceAssigned.getPrefix() + numberSequenceAssigned.getCurrentNumber())
                .createdAt(LocalDateTime.now())
                .issueDate(LocalDateTime.now())
                .expiryDate(LocalDateTime.now().plusYears(1))
                .status(Certificate.CertificateStatus.ACTIVE)
                .build();
        Certificate saved = certificateRepository.save(certificate);
        return certificateMapper.toDto(saved);
    }

    @Override
    public CertificateDTO findById(Long certificateId) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));
        return certificateMapper.toDto(cert);
    }

    @Override
    public Optional<CertificateDTO> findByApplicationId(Long applicationId) {
        return certificateRepository.findByApplication_ApplicationId(applicationId)
                .map(certificateMapper::toDto);
    }

    @Override
    public List<CertificateDTO> findAllActive() {
        return certificateRepository.findAll().stream()
                .filter(Certificate::isActive)
                .map(certificateMapper::toDto)
                .toList();
    }

    @Override
    public CertificateDTO updateStatus(Long certificateId, Certificate.CertificateStatus newStatus) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));

        cert.setStatus(newStatus);
        Certificate saved = certificateRepository.save(cert);
        return certificateMapper.toDto(saved);
    }

    @Override
    public void revokeCertificate(Long certificateId, String reason) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));

        cert.setStatus(Certificate.CertificateStatus.REVOKED);
        // TODO: add reason to audit log or separate Revocation entity later
        certificateRepository.save(cert);
    }

    @Override
    public Page<CertificateDTO> getCertificates(String search, Pageable pageable) {
        // You can enhance this later with Specification or QueryDSL
        if (search != null && !search.trim().isEmpty()) {
            // Simple example - improve with @Query in repo if needed
            return certificateRepository.findAll(pageable)
                    .map(certificateMapper::toDto);
        }
        return certificateRepository.findAll(pageable)
                .map(certificateMapper::toDto);
    }
    // LicenseService.java
    public Optional<Certificate> loadByApplicationAndSurveyor(Long applicationId, Long surveyorId) {
        return certificateRepository.findByApplication_ApplicationIdAndSurveyor_SurveyorId(applicationId, surveyorId);
    }
}
