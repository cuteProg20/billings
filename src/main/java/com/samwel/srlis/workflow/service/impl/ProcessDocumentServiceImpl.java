package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import com.samwel.srlis.workflow.entity.junction.ProcessDocumentId;
import com.samwel.srlis.workflow.mapper.junction.ProcessDocumentMapper;
import com.samwel.srlis.workflow.repository.DocumentRepository;
import com.samwel.srlis.workflow.repository.ProcessRepository;
import com.samwel.srlis.workflow.repository.ProcessDocumentRepository;
import com.samwel.srlis.workflow.service.ProcessDocumentService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessDocumentServiceImpl implements ProcessDocumentService {

    private final ProcessDocumentRepository processDocumentRepository;
    private final ProcessRepository processRepository;
    private final DocumentRepository documentRepository;
    private final ProcessDocumentMapper processDocumentMapper;

    @Override
    @Transactional
    public ProcessDocumentDTO createLink(ProcessDocumentDTO dto, List<Long> documentIds) {

        log.info("Attempting to link Process ID {} and Document ID {}", dto.getProcessId(), dto.getDocumentId());

        ProcessDocumentDTO processDocumentDTO = new ProcessDocumentDTO();

        // 2. Fetch parent entities for integrity
        Process process = processRepository.findById(dto.getProcessId())
                .orElseThrow(() -> new ResourceNotFoundException("Process", "Id", dto.getProcessId()));

        //iterate

        for (Long documentId : documentIds) {
            Document document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Document", "Id", documentId));

            // 3. Create the junction entity
            ProcessDocumentId id = new ProcessDocumentId(dto.getProcessId(), documentId);
            ProcessDocument link = ProcessDocument.builder()
                    .id(id)
                    .process(process)
                    .document(document)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            ProcessDocument savedLink = processDocumentRepository.save(link);

            log.info("Successfully linked Process {} and Document {}", dto.getProcessId(), documentId);
            ProcessDocumentDTO dto1 = processDocumentMapper.toDto(savedLink);
            processDocumentDTO = dto1;
        }
        return processDocumentDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcessDocumentDTO> getLinksByProcessId(Long processId) {
        log.debug("Fetching all document links for Process ID: {}", processId);

        List<ProcessDocument> links = processDocumentRepository.findById_ProcessId(processId);

        return links.stream()
                .map(processDocumentMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteLink(Long processId, Long documentId) {
        ProcessDocumentId id = new ProcessDocumentId(processId, documentId);

        if (!processDocumentRepository.existsById(id)) {
            log.warn("Attempted to delete non-existent link: P{} <-> D{}", processId, documentId);
            throw new ResourceNotFoundException("ProcessDocument Link", "CompositeId", id.toString());
        }

        processDocumentRepository.deleteById(id);
        log.info("Successfully deleted link between Process {} and Document {}", processId, documentId);
    }

    public void addLinks(Long processId, List<Long> documentIds) {
        if (documentIds == null || documentIds.isEmpty()) {
            return;
        }

        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException("Process not found: ", "Id", + processId));

        List<ProcessDocument> newLinks = new ArrayList<>();

        for (Long docId : documentIds) {
            if (docId == null) continue;

            // Skip if already linked (idempotent)
            if (processDocumentRepository.existsByProcessIdAndDocumentId(processId, docId)) {
                log.debug("Link already exists: Process {} <-> Document {}", processId, docId);
                continue;
            }

            Document document = documentRepository.findById(docId)
                    .orElseThrow(() -> new ResourceNotFoundException("Document not found: ", "docId", + docId));

            ProcessDocument link = new ProcessDocument();
            link.setProcess(process);
            link.setDocument(document);
            link.setCreatedAt(LocalDateTime.now());
            link.setUpdatedAt(LocalDateTime.now());

            newLinks.add(link);
        }

        if (!newLinks.isEmpty()) {
            processDocumentRepository.saveAll(newLinks);
            log.info("Added {} new document link(s) to Process {}", newLinks.size(), processId);
        }
    }

    /**
     * Remove a single link safely
     */
    @Override
    public void removeLink(Long processId, Long documentId) {
        if (processId == null || documentId == null) {
            processDocumentRepository.deleteByProcess_ProcessIdAndDocument_DocumentId(processId, documentId);
        }

        if (!processRepository.existsById(processId)) {
            throw new ResourceNotFoundException("Process not found: ", "processId" ,+ processId);
        }

        if (!documentRepository.existsById(documentId)) {
            log.warn("Document {} not found, but removing link anyway (orphaned reference)", documentId);
        }

        processDocumentRepository.deleteLink(processId, documentId);
        // Or use: processDocumentRepository.deleteLink(processId, documentId);
        log.info("Removed link: Process {} <-> Document {}", processId, documentId);
    }
}