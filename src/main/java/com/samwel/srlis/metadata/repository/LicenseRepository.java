package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.License;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface LicenseRepository extends JpaRepository<License, Long> {
    Optional<License> findBySurveyorSurveyorId(Long surveyorSurveyorId);
    Optional<License> findByApplication_ApplicationId(Long applicationId);
    boolean existsByApplication_ApplicationId(Long applicationId);
    Optional<License> findByApplication_ApplicationIdAndSurveyor_SurveyorId(Long applicationId, Long surveyorId);
}