package com.samwel.srlis.workflow.service;

import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DocumentService {
    Page<DocumentDTO> getDocuments(String searchTerm, Pageable pageable);
    DocumentDTO createDocument(DocumentDTO documentDTO);
    DocumentDTO getDocumentById(Long documentId);
    DocumentDTO updateDocument(Long documentId, DocumentDTO documentDTO);
    void deleteDocument(Long documentId);


    // Auxiliary method to manage the M:M link (CRUD for the junction table)
    void linkDocumentToProcess(Long documentId, Long processId);

    List<DocumentDTO> findAllDocuments();

    List<DocumentDTO> getDocumentsByIds(List<Long> ids);

}