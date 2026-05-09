package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.core.entity.projection.SurveyorPublicView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SurveyorRepository extends JpaRepository<Surveyor, Long> {

    // ── Existing queries — unchanged ─────────────────────────────────────────

    Optional<Surveyor> findByUser_UserId(Long userId);

    @Query("SELECT s FROM Surveyor s JOIN s.user u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(u.lastName)  LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(u.nin)       LIKE LOWER(CONCAT('%', :term, '%'))")
    Page<Surveyor> searchByNin(@Param("term") String term, Pageable pageable);

    Page<Surveyor> findByCategory(Surveyor.Category category, Pageable pageable);
    Page<Surveyor> findByEntityType(Surveyor.EntityType entityType, Pageable pageable);
    Page<Surveyor> findByStatus(Surveyor.SurveyorStatus status, Pageable pageable);

    boolean existsByRegistrationNumber(String registrationNumber);
    boolean existsByTin(String tin);
    boolean existsByBusinessLicense(String businessLicense);
    Optional<Surveyor> findSurveyorBySurveyorId(Long surveyorId);

    // ── PA-02: Public search ──────────────────────────────────────────────────
    /**
     * Three bugs fixed vs. the previous version:
     *
     * Bug 1 — HAVING without GROUP BY (HQL syntax error):
     *   HAVING is only valid after GROUP BY. Without aggregation there is no
     *   HAVING clause in HQL. The name/regNumber filter conditions have been
     *   moved into the WHERE clause where they belong.
     *
     * Bug 2 — LEFT JOIN defeated by WHERE on the joined table:
     *   Writing "WHERE l.status = ACTIVE OR l IS NULL" after a LEFT JOIN
     *   silently turns it into an INNER JOIN for all rows where l IS NOT NULL.
     *   Surveyors with an inactive/expired licence (l != null, l.status != ACTIVE)
     *   were being dropped entirely.
     *   Fix: move the licence-status filter into the JOIN condition using the
     *   HQL "WITH" keyword (equivalent to SQL ON-clause). This keeps the LEFT
     *   JOIN semantics — surveyors with no licence still appear with null fields.
     *
     * Bug 3 — Enum path used dollar-sign bytecode notation (License$LicenseStatus):
     *   JPQL/HQL requires the canonical dot-separated class name.
     *   Fixed to: com.samwel.srlis.metadata.entity.License.LicenseStatus.ACTIVE
     */
    @Query("""
            SELECT
                TRIM(CONCAT(
                    COALESCE(s.firstName, ''), ' ',
                    COALESCE(s.middleName, ''), ' ',
                    COALESCE(s.lastName, ''),
                    COALESCE(s.firmName, '')
                ))                          AS fullName,
                s.registrationNumber        AS registrationNumber,
                l.licenseNumber             AS licenseNumber,
                s.status                    AS status,
                s.category                  AS licenceType,
                l.expiryDate                AS expiryDate,
                s.suspensionNote            AS suspensionNote
            FROM Surveyor s
            LEFT JOIN s.licenses l
                WITH l.status = com.samwel.srlis.metadata.entity.License.LicenseStatus.ACTIVE
            WHERE
                LOWER(TRIM(CONCAT(
                    COALESCE(s.firstName, ''), ' ',
                    COALESCE(s.middleName, ''), ' ',
                    COALESCE(s.lastName, ''),
                    COALESCE(s.firmName, '')
                ))) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(s.registrationNumber) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY s.lastName ASC, s.firstName ASC, s.firmName ASC
            """)
    List<SurveyorPublicView> searchPublic(@Param("query") String query);

    // ── PA-03: QR code live lookup ────────────────────────────────────────────
    /**
     * Live DB lookup by licence number — never cached (TC-PA03-01).
     * INNER JOIN is intentional: if the licenseNumber exists it must
     * belong to a licence row, so there is always exactly one match or none.
     */
    @Query("""
            SELECT
                TRIM(CONCAT(
                    COALESCE(s.firstName, ''), ' ',
                    COALESCE(s.middleName, ''), ' ',
                    COALESCE(s.lastName, ''),
                    COALESCE(s.firmName, '')
                ))                          AS fullName,
                s.registrationNumber        AS registrationNumber,
                l.licenseNumber             AS licenseNumber,
                s.status                    AS status,
                s.category                  AS licenceType,
                l.expiryDate                AS expiryDate,
                s.suspensionNote            AS suspensionNote
            FROM Surveyor s
            JOIN s.licenses l
            WHERE l.licenseNumber = :licenseNumber
            """)
    Optional<SurveyorPublicView> findPublicByLicenseNumber(@Param("licenseNumber") String licenseNumber);
}