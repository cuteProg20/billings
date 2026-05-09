package com.samwel.srlis.workflow.mapper.junction;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.junction.ProcessDocumentDTO;
import com.samwel.srlis.workflow.entity.junction.ProcessDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface ProcessDocumentMapper {

    @Mapping(source = "id.processId", target = "processId")
    @Mapping(source = "id.documentId", target = "documentId")
    @Mapping(target = "existingDocumentIds", ignore = true)
    @Mapping(target = "documentIds", ignore = true)
    ProcessDocumentDTO toDto(ProcessDocument entity);

    @Mapping(target = "id.processId", source = "processId")
    @Mapping(target = "id.documentId", source = "documentId")
    @Mapping(target = "process", ignore = true)
    @Mapping(target = "document", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    ProcessDocument toEntity(ProcessDocumentDTO dto);
}
