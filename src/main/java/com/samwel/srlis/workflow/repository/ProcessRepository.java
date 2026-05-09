package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.Process;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProcessRepository extends JpaRepository<Process, Long> {
    Optional<Process> findByName(String name);

    Page<Process> findByNameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(
            String name, String displayName, Pageable pageable);

    @EntityGraph(attributePaths = {"processDocuments.document"})
    Optional<java.lang.Process> findWithDocumentsByProcessId(Long processId);

}