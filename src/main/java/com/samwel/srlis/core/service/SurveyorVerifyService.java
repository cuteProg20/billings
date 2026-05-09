package com.samwel.srlis.core.service;


import com.samwel.srlis.core.entity.projection.SurveyorPublicView;
import java.util.List;

public interface SurveyorVerifyService {

    /** PA-02: Full-text search by name or registration number. No PII returned. */
    List<SurveyorPublicView> search(String query);

    /**
     * PA-03: Live DB lookup by licence number for QR verification (TC-PA03-01).
     * Returns null if no licence with that number exists.
     *
     * Parameter renamed: licenceNumber → licenseNumber (matches License entity spelling).
     */
    SurveyorPublicView findByLicenseNumber(String licenseNumber);
}


