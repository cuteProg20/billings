package com.samwel.srlis.core.entity.projection;

import com.samwel.srlis.actor.entity.Surveyor.SurveyorStatus;
import java.time.LocalDateTime;

/**
 * Read-only JPA projection for the public verify API (PA-02, PA-03).
 * Only safe public fields — no PII (TC-PA02-02).
 *
 * Field → source mapping:
 *   fullName           ← CONCAT(s.firstName, s.middleName, s.lastName)     [JPQL]
 *   registrationNumber ← Surveyor.registrationNumber
 *   licenseNumber      ← License.licenseNumber                             [JOIN]
 *   status             ← Surveyor.status  (SurveyorStatus enum)
 *   licenceType        ← Surveyor.category.label  (e.g. "Fully Registered")
 *   expiryDate         ← License.expiryDate  (LocalDateTime)               [JOIN]
 *   suspensionNote     ← Surveyor.suspensionNote  (new column — see entity)
 *
 * Deliberately excluded (PII): phone, email, nin, tin, passportNumber,
 *   postalAddress, plotNumber, brela, businessLicense
 */
public interface SurveyorPublicView {

    /** Concatenated name (individual) or firm name. */
    String getFullName();

    /** e.g. "LS/2019/0042" */
    String getRegistrationNumber();

    /** Licence number printed on the certificate and encoded in the QR code. */
    String getLicenseNumber();

    /** ACTIVE | INACTIVE | SUSPENDED */
    SurveyorStatus getStatus();

    /**
     * Derived from Surveyor.category label — e.g. "Fully Registered",
     * "Consultant", "Technician". Serves as the licence type shown on the
     * public verify card.
     */
    String getLicenceType();

    /** Licence expiry date-time from License.expiryDate. */
    LocalDateTime getExpiryDate();

    /**
     * Set by admin when suspending a surveyor.
     * Null unless status = SUSPENDED.
     */
    String getSuspensionNote();
}
