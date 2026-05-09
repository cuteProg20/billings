package com.samwel.srlis.metadata.service;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.metadata.dto.CertificateDTO;
import com.samwel.srlis.metadata.entity.Certificate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CertificateService {

    CertificateDTO generateCertificate(Surveyor surveyor, User user, Long applicationId);

    CertificateDTO findById(Long certificateId);

    Optional<CertificateDTO> findByApplicationId(Long applicationId);

    List<CertificateDTO> findAllActive();

    CertificateDTO updateStatus(Long certificateId, Certificate.CertificateStatus newStatus);

    void revokeCertificate(Long certificateId, String reason);

    Page<CertificateDTO> getCertificates(String search, Pageable pageable);

    // CertificateService.java
    Optional<Certificate> loadByApplicationAndSurveyor(Long applicationId, Long surveyorId) ;

}