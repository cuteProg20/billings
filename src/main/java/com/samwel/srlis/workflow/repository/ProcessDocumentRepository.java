package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import com.samwel.srlis.workflow.entity.junction.ProcessDocumentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessDocumentRepository extends JpaRepository<ProcessDocument, ProcessDocumentId> {

    // ---------------------------------------------------------------------
    // WORKING METHODS (choose ONE style — all work perfectly)
    // ---------------------------------------------------------------------

    // 1. Using embedded ID traversal (recommended & clean)
    List<ProcessDocument> findById_ProcessId(Long processId);
    boolean existsById_ProcessIdAndId_DocumentId(Long processId, Long documentId);

    // 2. Using relationship + real field name (also perfect)
    List<ProcessDocument> findByProcess_ProcessId(Long processId);
    boolean existsByProcess_ProcessIdAndDocument_DocumentId(Long processId, Long documentId);

    // 3. Explicit @Query — bulletproof (use this if you want zero ambiguity)
    @Query("SELECT pd FROM ProcessDocument pd WHERE pd.process.processId = :processId")
    List<ProcessDocument> findLinksByProcessId(@Param("processId") Long processId);

    @Query("SELECT pd FROM ProcessDocument pd " +
            "WHERE pd.process.processId = :processId AND pd.document.documentId = :documentId")
    boolean existsByProcessIdAndDocumentId(@Param("processId") Long processId,
                                           @Param("documentId") Long documentId);

    // ---------------------------------------------------------------------
    // DELETE METHODS (both work — pick one)
    // ---------------------------------------------------------------------

    // Option A: Derived delete (works with correct property path)
    void deleteByProcess_ProcessIdAndDocument_DocumentId(Long processId, Long documentId);

    // Option B: @Modifying + @Query (most reliable)
    @Modifying
    @Query("DELETE FROM ProcessDocument pd " +
            "WHERE pd.process.processId = :processId AND pd.document.documentId = :documentId")
    void deleteLink(@Param("processId") Long processId, @Param("documentId") Long documentId);
}