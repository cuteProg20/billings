package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    /**
     * Find all attachments belonging to a specific application
     */
    List<Attachment> findByApplication_ApplicationId(Long applicationId);
    List<Attachment> findByApplication_ApplicationIdAndType(Long applicationId, String type);
    List<Attachment> findByApplication_ApplicationIdAndFieldName(Long applicationId, String fieldName);
    List<Attachment> findByInvoice_InvoiceId(Long invoiceId);
    void deleteByApplication_ApplicationIdAndAttachmentId(Long applicationId, Long attachmentId);
    List<Attachment> findByApplication_ApplicationIdAndVerificationCheck(
            Long applicationId, Attachment.VerificationCheck check);
}
