package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import com.samwel.srlis.workflow.entity.junction.ProcessDocumentId;
import com.samwel.srlis.workflow.mapper.DocumentMapper;
import com.samwel.srlis.workflow.repository.DocumentRepository;
import com.samwel.srlis.workflow.repository.ProcessDocumentRepository;
import com.samwel.srlis.workflow.repository.ProcessRepository;
import com.samwel.srlis.workflow.service.DocumentService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final ProcessRepository processRepository;
    private final ProcessDocumentRepository processDocumentRepository;
    private final DocumentMapper documentMapper;
    private static final String RESOURCE_NAME = "Document";

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> getDocuments(String searchTerm, Pageable pageable) {
        log.info("Fetching documents. Search Term: '{}', Page: {}", searchTerm, pageable.getPageNumber());

        Page<Document> documentPage;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            documentPage = documentRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    searchTerm, searchTerm, pageable);
        } else {
            documentPage = documentRepository.findAll(pageable);
        }

        return documentPage.map(documentMapper::toDto);
    }

    @Override
    @Transactional
    public DocumentDTO createDocument(DocumentDTO documentDTO) {
        log.info("Attempting to create new document with title: {}", documentDTO.getTitle());

        if (documentRepository.findByTitle(documentDTO.getTitle()).isPresent()) {
            throw new IllegalArgumentException("Document title must be unique: " + documentDTO.getTitle());
        }

        Document document = documentMapper.toEntity(documentDTO);
        document.setCreatedAt(LocalDateTime.now());

        Document savedDocument = documentRepository.save(document);
        log.info("Document created successfully with ID: {}", savedDocument.getDocumentId());

        return documentMapper.toDto(savedDocument);
    }

    @Override
    @Transactional
    public void linkDocumentToProcess(Long documentId, Long processId) {
        log.info("Linking Document ID {} to Process ID {}", documentId, processId);

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", documentId));

        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new ResourceNotFoundException("Process", "Id", processId));

        // Create and save the junction entity
        ProcessDocumentId id = new ProcessDocumentId(processId, documentId);

        ProcessDocument link = ProcessDocument.builder()
                .id(id)
                .process(process)
                .document(document)
                .createdAt(LocalDateTime.now())
                .build();

        processDocumentRepository.save(link);
        log.info("Link created between Document {} and Process {}.", documentId, processId);
    }

    // NOTE: Remaining CRUD methods (getById, update, delete) follow standard structure.

    @Override
    public DocumentDTO getDocumentById(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", documentId));
        return documentMapper.toDto(document);
    }

    @Override
    public DocumentDTO updateDocument(Long documentId, DocumentDTO documentDTO) {
        log.info("Updating document with ID: {}", documentId);
        Document existingDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", documentId));

        Document updatedDocument = documentMapper.toEntity(documentDTO);
        updatedDocument.setDocumentId(documentId);
        updatedDocument.setCreatedAt(existingDocument.getCreatedAt());
        updatedDocument.setUpdatedAt(LocalDateTime.now());

        return documentMapper.toDto(documentRepository.save(updatedDocument));
    }

    @Override
    public void deleteDocument(Long documentId) {
        log.warn("Soft deleting document with ID: {}", documentId);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", documentId));

        document.setDeletedAt(LocalDateTime.now());
        documentRepository.save(document);
        log.info("Document ID {} marked as deleted.", documentId);
    }

    /**
     * @return
     */
    @Override
    public List<DocumentDTO> findAllDocuments() {
        return documentMapper.toDtoList(documentRepository.findAll());
    }

    @Override
    public List<DocumentDTO> getDocumentsByIds(List<Long> ids) {
        return documentRepository.findAllById(ids).stream()
                .map(documentMapper::toDto)
                .toList();
    }
}