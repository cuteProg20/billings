package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByApplicationApplicationId(Long applicationId);

    Optional<Certificate> findBySurveyorSurveyorId(Long userId);

    boolean existsByApplicationApplicationId(Long applicationId);

    @Query("SELECT c FROM Certificate c WHERE c.application.applicationId = :applicationId")
    Optional<Certificate> findByApplication_ApplicationId(@Param("applicationId") Long applicationId);

    Optional<Certificate> findBySurveyor_SurveyorId(Long userId);

    boolean existsByApplication_ApplicationId(Long applicationId);

    List<Certificate> findByStatusAndExpiryDateBefore(
            Certificate.CertificateStatus status, LocalDateTime date);

    Optional<Certificate> findByApplication_ApplicationIdAndSurveyor_SurveyorId(Long applicationId, Long surveyorId);
}
