package com.samwel.srlis.workflow.controller;


import com.samwel.srlis.workflow.entity.Attachment;
import com.samwel.srlis.workflow.repository.AttachmentRepository;
import com.samwel.srlis.workflow.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/workflows/attachments")
@RequiredArgsConstructor
@Slf4j
public class AttachmentController {


    private final AttachmentService attachmentService;
    private final AttachmentRepository attachmentRepository;

    @GetMapping("/download/{attachmentId}")
    public String downloadAttachment(@PathVariable("attachmentId") Long attachmentId){
        log.info("Downloading attachment {}", attachmentId);
        return "redirect:/workflows/attachments";
    }
    @GetMapping("/view/{attachmentId}")
    public ResponseEntity<Resource> viewAttachment(@PathVariable("attachmentId") Long attachmentId) {
        log.info("Viewing attachment {}", attachmentId);

        // 1. Fetch metadata from database
        Attachment attachment = attachmentRepository.findById(attachmentId).orElseThrow(null);

        Path path = Paths.get(attachment.getFilePath());
        Resource resource = new FileSystemResource(path);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        // 3. Determine the content type (PDF, Image, etc.)
        String contentType = attachment.getFileType(); // e.g., "application/pdf"
        if (contentType == null) contentType = "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                // "inline" opens it in the browser; "attachment" forces download
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + attachment.getFileName() + "\"")
                .body(resource);
    }

    @GetMapping("/approves")
    public String approveDocuments(
            @RequestParam("applicationId") Long applicationId,
            @RequestParam(value = "verifiedDocs", required = false) List<Long> verifiedDocs,
            RedirectAttributes redirectAttributes) {

        log.info("Approving documents {}", verifiedDocs.toString(), verifiedDocs.iterator().next());

        // 1. Check if any documents were actually selected
        if (verifiedDocs == null || verifiedDocs.isEmpty()) {
            // Handle the case where the URL is just ?applicationId=37
            System.out.println("No documents selected for Application ID: " + applicationId);
            redirectAttributes.addFlashAttribute("error", "No documents were selected for approval.");
        } else {
            // 2. Process the list (e.g., update database status to 'APPROVED')
            for (Long verifiedDoc : verifiedDocs){
                log.info("Approving documents {}", verifiedDoc);
                Attachment attachment = attachmentRepository.findById(verifiedDoc).orElse(null);
                if (attachment != null) {
                    attachment.setVerificationCheck(Attachment.VerificationCheck.APPROVED);
                    attachment.setUpdatedAt(LocalDateTime.now());
                    attachmentRepository.save(attachment);

                    log.info("Approved Document {}", verifiedDoc);
                }
            }
            redirectAttributes.addFlashAttribute("success", "Selected documents approved successfully.");
        }

        // 3. Redirect back to the application form
        return "redirect:/workflows/applications/" + applicationId + "/edit";
    }
}
