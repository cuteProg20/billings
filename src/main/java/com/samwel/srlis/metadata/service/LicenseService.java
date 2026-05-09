package com.samwel.srlis.metadata.service;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.metadata.dto.LicenseDTO;
import com.samwel.srlis.metadata.entity.License;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;


public interface LicenseService {

    LicenseDTO issueLicense(Surveyor  surveyor ,Long userId, Long applicationId);
    LicenseDTO getLicenseById(Long id);
    Optional<LicenseDTO> findByApplicationId(Long applicationId);
    Page<LicenseDTO> getLicenses(String search, Pageable pageable);   // ← added for pagination
    List<LicenseDTO> getAllLicenses();
    void revokeLicense(Long id);
    Optional<License> loadByApplicationAndSurveyor(Long applicationId, Long surveyorId) ;
}