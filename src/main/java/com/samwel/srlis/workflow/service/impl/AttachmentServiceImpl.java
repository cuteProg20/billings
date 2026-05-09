package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.workflow.dto.AttachmentDTO;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import com.samwel.srlis.workflow.mapper.AttachmentMapper;
import com.samwel.srlis.workflow.repository.AttachmentRepository;
import com.samwel.srlis.workflow.service.AttachmentService;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final AttachmentMapper attachmentMapper;

    /**
     * Returns all attachments associated with a specific application
     */
    public List<AttachmentDTO> getAttachmentsByApplicationId(Long applicationId) {
        if (applicationId == null) {
            log.warn("Attempted to fetch attachments with null application ID");
            return Collections.emptyList();
        }

        return attachmentRepository.findByApplication_ApplicationId(applicationId)
                .stream()
                .map(attachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Returns attachments filtered by field name (e.g., "incorporationCert")
     */
    public List<AttachmentDTO> getAttachmentsByApplicationIdAndFieldName(Long applicationId, String fieldName) {
        if (applicationId == null || StringUtils.isBlank(fieldName)) {
            return Collections.emptyList();
        }

        return attachmentRepository.findByApplication_ApplicationIdAndFieldName(applicationId, fieldName.trim())
                .stream()
                .map(attachmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * @param file
     * @param fieldName
     * @param application
     * @return
     * @throws IOException
     */
    @Override
    public Attachment saveFile(MultipartFile file, String fieldName, Application application) throws IOException {
        return null;
    }
}
