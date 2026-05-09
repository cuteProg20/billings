package com.samwel.srlis.core.utils;

import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class FileService {

    @Value("${file.upload-dir:uploads/documents}")
    private String uploadDir;

    public Attachment saveAttachment(MultipartFile file, String fieldName, Application application) throws IOException {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(root)) Files.createDirectories(root);

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path target = root.resolve(fileName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return Attachment.builder()
                .fileName(file.getOriginalFilename())
                .filePath(target.toString())
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .type(Attachment.AttachmentType.REQUIREMENT)
                .fieldName(fieldName)
                .application(application)
                .createdAt(LocalDateTime.now())
                .build();
    }
}