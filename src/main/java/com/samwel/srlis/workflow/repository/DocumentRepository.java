package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    Page<Document> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String title, String description, Pageable pageable);
    Optional<Document> findByTitle(String title);

    List<Document> findAll();

    //List<DocumentDTO> getDocumentsByDocumentIds(List<Long> ids);

    List<Document> findByDocumentType(Document.DocumentType type);

}