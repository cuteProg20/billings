package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.junction.ApplicationPanelAssessment;
import com.samwel.srlis.workflow.entity.junction.AssessmentOutcome;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationPanelAssessmentRepository extends JpaRepository<ApplicationPanelAssessment, Long> {

    // Basic finds
    Optional<ApplicationPanelAssessment> findByPanelAssessmentId(Long id);  // Redundant but explicit

    // By Application (core relationship)
    List<ApplicationPanelAssessment> findByApplication_ApplicationId(Long applicationId);
    Page<ApplicationPanelAssessment> findByApplication_ApplicationId(Long applicationId, Pageable pageable);  // Paginated

    // By Outcome
    List<ApplicationPanelAssessment> findByOutcome(AssessmentOutcome outcome);
    List<ApplicationPanelAssessment> findByOutcomeIn(List<AssessmentOutcome> outcomes);  // Multiple outcomes

    // By Dates
    List<ApplicationPanelAssessment> findByAssessmentDate(LocalDateTime date);
    List<ApplicationPanelAssessment> findByAssessmentDateBetween(LocalDateTime start, LocalDateTime end);
    List<ApplicationPanelAssessment> findByAssessmentDateAfter(LocalDateTime after);

    // By Score
    List<ApplicationPanelAssessment> findByScoreGreaterThanEqual(BigDecimal minScore);
    List<ApplicationPanelAssessment> findByScoreLessThan(BigDecimal maxScore);

    // By Flags
    List<ApplicationPanelAssessment> findByIsInterview(Boolean isInterview);

    // Combined (e.g., for reports)
    List<ApplicationPanelAssessment> findByApplication_ApplicationIdAndOutcome(Long applicationId, AssessmentOutcome outcome);
    Page<ApplicationPanelAssessment> findByOutcomeAndAssessmentDateBetween(AssessmentOutcome outcome, LocalDateTime start, LocalDateTime end, Pageable pageable);

    // Custom JPQL for complex (e.g., with panel members count)
    @Query("SELECT a FROM ApplicationPanelAssessment a WHERE SIZE(a.panelMembers) >= :minMembers")
    List<ApplicationPanelAssessment> findByPanelMembersSizeGreaterThanEqual(int minMembers);

    // More edge-case finds
    List<ApplicationPanelAssessment> findByPanelChairName(String chairName);
    List<ApplicationPanelAssessment> findByAssessmentNotesContaining(String keyword);  // Full-text like search
}