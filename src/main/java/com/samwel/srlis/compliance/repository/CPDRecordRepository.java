package com.samwel.srlis.compliance.repository;

import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CPDRecordRepository extends JpaRepository<CPDRecord, Long> {

    Page<CPDRecord> findBySurveyor_SurveyorId(Long surveyorId, Pageable pageable);

    Page<CPDRecord> findByApprovalStatus(CPDRecord.ApprovalStatus status, Pageable pageable);

    /**
     * Sum approved points for a surveyor within a given calendar year.
     * Used by CM-01 for dashboard progress ring.
     */
    @Query("""
            SELECT COALESCE(SUM(c.points), 0)
            FROM CPDRecord c
            WHERE c.surveyor.surveyorId = :surveyorId
              AND c.approvalStatus = 'APPROVED'
              AND YEAR(c.activityDate) = :year
            """)
    int sumApprovedPointsByYear(@Param("surveyorId") Long surveyorId,
                                @Param("year") int year);

    /**
     * Sum pending points — informational only, not counted toward compliance.
     */
    @Query("""
            SELECT COALESCE(SUM(c.points), 0)
            FROM CPDRecord c
            WHERE c.surveyor.surveyorId = :surveyorId
              AND c.approvalStatus = 'PENDING'
              AND YEAR(c.activityDate) = :year
            """)
    int sumPendingPointsByYear(@Param("surveyorId") Long surveyorId,
                               @Param("year") int year);

    /**
     * Fetch all surveyors whose approved points are below the required threshold.
     * Used by CM-03 monthly cron.
     */
    @Query("""
            SELECT DISTINCT c.surveyor.surveyorId
            FROM CPDRecord c
            WHERE c.approvalStatus = 'APPROVED'
              AND YEAR(c.activityDate) = :year
            GROUP BY c.surveyor.surveyorId
            HAVING SUM(c.points) < :threshold
            """)
    List<Long> findNonCompliantSurveyorIds(@Param("year") int year,
                                           @Param("threshold") int threshold);

    boolean existsBySurveyor_SurveyorIdAndApprovalStatus(Long surveyorId, CPDRecord.ApprovalStatus status);
}
