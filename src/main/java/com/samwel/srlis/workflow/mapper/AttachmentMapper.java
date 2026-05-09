package com.samwel.srlis.workflow.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.AttachmentDTO;
import com.samwel.srlis.workflow.entity.Attachment;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface AttachmentMapper {

    // ── Entity → DTO ──────────────────────────────────────────────────────────

    @Mapping(source = "application.applicationId", target = "applicationId")
    @Mapping(source = "invoice.invoiceId",          target = "invoiceId")
    @Mapping(source = "panelAssessment.panelAssessmentId",         target = "panelAssessmentId")
    AttachmentDTO toDTO(Attachment attachment);

    List<AttachmentDTO> toDTOList(List<Attachment> attachments);

    // ── DTO → Entity ──────────────────────────────────────────────────────────

    @Mapping(target = "attachmentId",    ignore = true)
    @Mapping(target = "filePath",        ignore = true)
    @Mapping(target = "fileSize",        ignore = true)
    @Mapping(target = "application",     ignore = true)
    @Mapping(target = "invoice",         ignore = true)
    @Mapping(target = "panelAssessment", ignore = true)
    @Mapping(target = "createdAt",       ignore = true)
    @Mapping(target = "updatedAt",       ignore = true)
    @Mapping(target = "deletedAt",       ignore = true)
    Attachment toEntity(AttachmentDTO dto);

    // ── Partial update (PATCH) ────────────────────────────────────────────────

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "attachmentId",    ignore = true)
    @Mapping(target = "filePath",        ignore = true)
    @Mapping(target = "fileSize",        ignore = true)
    @Mapping(target = "application",     ignore = true)
    @Mapping(target = "invoice",         ignore = true)
    @Mapping(target = "panelAssessment", ignore = true)
    @Mapping(target = "createdAt",       ignore = true)
    @Mapping(target = "updatedAt",       ignore = true)
    @Mapping(target = "deletedAt",       ignore = true)
    void updateFromDTO(AttachmentDTO dto, @MappingTarget Attachment attachment);
}