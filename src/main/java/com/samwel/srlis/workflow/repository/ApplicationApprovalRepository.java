package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationApprovalRepository extends JpaRepository<ApplicationApproval, Long> {

    List<ApplicationApproval> findByApplicationApplicationIdOrderByActedAtAsc(Long applicationId);

    Optional<ApplicationApproval> findByApplicationApplicationIdAndIsCurrentTrue(Long applicationId);

    List<ApplicationApproval> findByApprovalStageStageNameAndIsCurrentTrue(String stageName);

    @Query("SELECT aa FROM ApplicationApproval aa WHERE aa.approver.userId = :userId AND aa.isCurrent = true")
    List<ApplicationApproval> findCurrentTasksForUser(Long userId);

    // If by approvalFLow (your level code like LEVEL_3)
    List<ApplicationApproval> findByApprovalStageApprovalFLowAndIsCurrentTrue(String approvalFlow);

    /**
     * Find all approvals with eager fetch of related entities (approver, stage)
     */
    @Query("SELECT aa FROM ApplicationApproval aa " +
            "LEFT JOIN FETCH aa.approver " +
            "LEFT JOIN FETCH aa.approvalStage " +
            "WHERE aa.application.applicationId = :applicationId " +
            "ORDER BY aa.actedAt ASC")
    List<ApplicationApproval> findByApplicationIdWithDetails(@Param("applicationId") Long applicationId);

}