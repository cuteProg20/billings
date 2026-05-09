package com.samwel.srlis.workflow.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.DocumentDTO;
import com.samwel.srlis.workflow.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface DocumentMapper {
    //@Mapping(target = "processCount", expression = "java(document.getProcessDocuments() != null ? document.getProcessDocuments().size() : 0)")
    DocumentDTO toDto(Document document);

    //@Mapping(target = "processDocuments", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Document toEntity(DocumentDTO dto);

    List<DocumentDTO> toDtoList(List<Document> entities);
}
