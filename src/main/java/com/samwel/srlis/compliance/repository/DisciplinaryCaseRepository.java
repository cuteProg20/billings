package com.samwel.srlis.compliance.repository;

import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DisciplinaryCaseRepository extends JpaRepository<DisciplinaryCase, Long> {

    Optional<DisciplinaryCase> findByCaseNumber(String caseNumber);

    Page<DisciplinaryCase> findBySurveyor_SurveyorId(Long surveyorId, Pageable pageable);

    Page<DisciplinaryCase> findByStatus(DisciplinaryCase.CaseStatus status, Pageable pageable);

    long countByStatus(DisciplinaryCase.CaseStatus status);

    boolean existsByCaseNumber(String caseNumber);

    /** Count badges for Kanban board columns (TC-CM04-03). */
    @Query("""
            SELECT d.status AS status, COUNT(d) AS total
            FROM DisciplinaryCase d
            GROUP BY d.status
            """)
    List<StatusCountProjection> countByStatusGrouped();

    /** Counts cases by status opened within a quarter window (CM-06). */
    @Query("""
            SELECT COUNT(d)
            FROM DisciplinaryCase d
            WHERE d.openedAt >= :from AND d.openedAt < :to
              AND d.status = :status
            """)
    long countByStatusAndPeriod(
            @Param("status") DisciplinaryCase.CaseStatus status,
            @Param("from")   LocalDateTime from,
            @Param("to")     LocalDateTime to);

    interface StatusCountProjection {
        DisciplinaryCase.CaseStatus getStatus();
        Long getTotal();
    }
}
