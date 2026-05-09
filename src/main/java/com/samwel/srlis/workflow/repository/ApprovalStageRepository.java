//package com.samwel.srlis.workflow.repository;
//
//import com.samwel.srlis.workflow.entity.ApprovalStage;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface ApprovalStageRepository extends JpaRepository<ApprovalStage, Long> {
//
//    @Query("SELECT COUNT(s) > 0 FROM ApprovalStage s " +
//            "WHERE s.process.processId = :processId " +
//            "  AND s.isBillable = TRUE " +
//            "  AND s.approvalStageId <> :currentStageId")
//    boolean existsBillableStageExceptCurrent(@Param("processId") Long processId, @Param("currentStageId") Long currentStageId);
//
//    // Fix applied: find by FK (ProcessId) and sort by Stage name
//    List<ApprovalStage> findByProcessProcessIdOrderByStageAsc(Long processId);
//
//    @Override
//    List<ApprovalStage> findAll();
//
//    Optional<ApprovalStage> findByProcessProcessIdAndStageCodeIgnoreCase(Long processId, String stageCode);
//
//    boolean existsByProcessProcessIdAndStageName(Long processId, String stageName);
//
//    void deleteByProcessProcessId(Long processId);
//
//    // Pagination for global list view
//    Page<ApprovalStage> findByProcessProcessId(Long processId, Pageable pageable);
//
//    List<ApprovalStage> findByProcessProcessId(Long processId);
//
//    List<ApprovalStage> findByProcessProcessIdAndIsBillableTrue(Long processId);
//
//    Page<ApprovalStage> findByStageNameContainingIgnoreCaseOrApprovalFLowContainingIgnoreCaseOrRollbackApprovalLevelContainingIgnoreCase(
//            String stageName, String approvalFLow, String resubmitFlow, Pageable pageable);
//
//    List<ApprovalStage> findByProcessProcessIdOrderBySequenceAsc(Long workflowId);
//
//    Optional<ApprovalStage> findByProcessProcessIdAndSequence(Long workflowId, Integer sequence);
//
//    Optional<ApprovalStage> findByProcessProcessIdAndApprovalFlow(Long workflowId, String approvalLevel);
//}

package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.ApprovalStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalStageRepository extends JpaRepository<ApprovalStage, Long> {
    @Query("SELECT COUNT(s) > 0 FROM ApprovalStage s " +
            "WHERE s.process.processId = :processId " +
            "  AND s.isBillable = TRUE " +
            "  AND s.approvalStageId <> :currentStageId")
    boolean existsBillableStageExceptCurrent(
            @Param("processId") Long processId,
            @Param("currentStageId") Long currentStageId);
    List<ApprovalStage> findByProcessProcessIdOrderByStageNameAsc(Long processId);
    @Override
    List<ApprovalStage> findAll();

    boolean existsByProcessProcessIdAndStageName(Long processId, String stageName);
    void deleteByProcessProcessId(Long processId);
    Page<ApprovalStage> findByProcessProcessId(Long processId, Pageable pageable);
    List<ApprovalStage> findByProcessProcessId(Long processId);
    List<ApprovalStage> findByProcessProcessIdAndIsBillableTrue(Long processId);
    Page<ApprovalStage> findByStageNameContainingIgnoreCaseOrApprovalFLowContainingIgnoreCaseOrRollbackApprovalLevelContainingIgnoreCase(
            String stageName,
            String approvalFLow,
            String resubmitFlow,
            Pageable pageable);
    List<ApprovalStage> findByProcessProcessIdOrderBySequenceAsc(Long processId);
    Optional<ApprovalStage> findByProcessProcessIdAndSequence(
            Long processId, Integer sequence);
    Optional<ApprovalStage> findByProcessProcessIdAndApprovalFLow(
            Long processId, String approvalFLow);

}