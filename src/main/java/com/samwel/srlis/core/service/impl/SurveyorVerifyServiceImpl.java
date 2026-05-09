package com.samwel.srlis.core.service.impl;


import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.core.entity.projection.SurveyorPublicView;
import com.samwel.srlis.core.service.SurveyorVerifyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SurveyorVerifyServiceImpl implements SurveyorVerifyService {

    private final SurveyorRepository surveyorRepository;

    /**
     * PA-02: Delegates to corrected JPQL query.
     * Blank/null queries return an empty list rather than hitting the DB.
     */
    @Override
    public List<SurveyorPublicView> search(String query) {
        if (query == null || query.isBlank()) return List.of();
        return surveyorRepository.searchPublic(query.trim());
    }

    /**
     * PA-03: Live lookup — not cached (TC-PA03-01).
     * Uses licenseNumber (License entity spelling, not "licence").
     */
    @Override
    public SurveyorPublicView findByLicenseNumber(String licenseNumber) {
        return surveyorRepository
                .findPublicByLicenseNumber(licenseNumber)
                .orElse(null);
    }
}
