package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.dto.ProcessDTO;
import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import com.samwel.srlis.workflow.mapper.DocumentMapper;
import com.samwel.srlis.workflow.mapper.ProcessMapper;
import com.samwel.srlis.workflow.repository.DocumentRepository;
import com.samwel.srlis.workflow.repository.ProcessRepository;
import com.samwel.srlis.workflow.service.ProcessService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // SLF4J
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessServiceImpl implements ProcessService {

    private final ProcessRepository processRepository;
    private final ProcessMapper processMapper;
    private static final String RESOURCE_NAME = "Process";
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ProcessDTO> getProcesses(String searchTerm, Pageable pageable) {
        log.info("Fetching processes. Search Term: '{}', Page: {}", searchTerm, pageable.getPageNumber());

        Page<Process> processPage;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            processPage = processRepository.findByNameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(
                    searchTerm, searchTerm, pageable);
            log.debug("Found {} results for search term '{}'", processPage.getTotalElements(), searchTerm);
        } else {
            processPage = processRepository.findAll(pageable);
            log.debug("Found {} total processes (no search term)", processPage.getTotalElements());
        }

        return processPage.map(processMapper::toDto);
    }

    @Override
    @Transactional
    public ProcessDTO createProcess(ProcessDTO processDTO) {
        log.info("Attempting to create new process: {}", processDTO.getName());

        if (processRepository.findByName(processDTO.getName()).isPresent()) {
            log.warn("Creation failed: Process name already exists: {}", processDTO.getName());
            throw new IllegalArgumentException("Process name must be unique: " + processDTO.getName());
        }

        Process process = processMapper.toEntity(processDTO);
        process.setCreatedAt(LocalDateTime.now());
        process.setUpdatedAt(LocalDateTime.now());
        process.setName(processDTO.getName());
        process.setDisplayName(processDTO.getDisplayName());

        Process savedProcess = processRepository.save(process);
        log.info("Process created successfully with ID: {}", savedProcess.getProcessId());

        return processMapper.toDto(savedProcess);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcessDTO getProcessById(Long processId) {
        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", processId));
        return processMapper.toDto(process);
    }

    @Override
    @Transactional
    public ProcessDTO updateProcess(Long processId, ProcessDTO processDTO) {
        log.info("Updating process with ID: {}", processId);

        Process existingProcess = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", processId));

        Process updatedProcess = processMapper.toEntity(processDTO);

        // Preserve ID and audit fields
        updatedProcess.setProcessId(processId);
        updatedProcess.setCreatedAt(existingProcess.getCreatedAt());
        updatedProcess.setUpdatedAt(LocalDateTime.now());

        log.info("Process ID {} updated successfully.", processId);
        return processMapper.toDto(processRepository.save(updatedProcess));
    }

    @Override
    @Transactional
    public void deleteProcess(Long processId) {
        log.warn("Soft deleting process with ID: {}", processId);

        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", processId));

        process.setDeletedAt(LocalDateTime.now());
        processRepository.save(process);

        log.info("Process ID {} marked as deleted.", processId);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcessDTO getProcessByName(String name) {
        Process process = processRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Name", name));
        return processMapper.toDto(process);
    }

    /**
     * @param processId
     * @param newDocumentIds
     */
    @Override
    @Transactional
    public void updateProcessDocuments(Long processId, List<Long> newDocumentIds) {
        log.info("Updating document assignments for Process ID: {}", processId);

        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException("Process", "id", processId));

        // 1. Fetch managed references for new Documents
        Set<Document> newDocuments = newDocumentIds.stream()
                .map(documentRepository::getReferenceById)
                .collect(Collectors.toSet());

        // 2. Clear existing assignments from the collection on the owning side (ProcessDocument).
        // NOTE: Setting orphanRemoval=true is recommended for the OneToMany side if you use clear().
        process.getProcessDocuments().clear();

        // 3. Create the new collection of junction entities (ProcessDocument)
        // We must commit the clear() operation before adding new managed entities.
        processRepository.saveAndFlush(process);

        Set<ProcessDocument> newAssignments = newDocuments.stream()
                .map(document -> {
                    ProcessDocument assignment = new ProcessDocument();
                    assignment.setProcess(process);
                    assignment.setDocument(document);
                    return assignment;
                })
                .collect(Collectors.toSet());

        // 4. Add the correctly typed junction entities back to the collection
        process.getProcessDocuments().addAll(newAssignments);

        // 5. Save the owner (which cascades the saves/updates to the junction table entries)
        processRepository.save(process);
        log.info("Successfully updated {} document assignments for Process ID: {}", newAssignments.size(), processId);
    }

    /**
     * @param processId
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public ProcessDocumentDTO getAssignmentDTOForProcess(Long processId) {

        // 1. Fetch the Process entity
        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException("Process", "id", processId));

        // 2. Extract existing Document IDs from the M:M relationship.
        // The relationship is managed via a junction table/entity (ProcessDocument).
        Set<Long> existingIds = process.getProcessDocuments().stream()
                // Map the junction entity (ProcessDocument) to the target Document entity's ID
                .map(ProcessDocument::getDocument)
                .map(Document::getDocumentId)
                .collect(Collectors.toSet());

        // 3. MapStruct/Lombok Builder handles creation of the DTO
        return ProcessDocumentDTO.builder()
                .processId(processId)
                .existingDocumentIds(existingIds)
                .build();
    }

    /**
     * @param processId
     */
    @Override
    public void addStageToProcess(Long processId) {

    }
}