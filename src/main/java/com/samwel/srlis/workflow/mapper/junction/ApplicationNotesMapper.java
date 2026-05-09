package com.samwel.srlis.workflow.mapper.junction;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.junction.ApplicationNotesDTO;
import com.samwel.srlis.workflow.entity.junction.ApplicationNotes;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapStructConfig.class)
public interface ApplicationNotesMapper {

    @Mapping(source = "application.applicationId", target = "applicationId")
    ApplicationNotesDTO toDto(ApplicationNotes entity);

    @Mapping(source = "applicationId", target = "application.applicationId")
    ApplicationNotes toEntity(ApplicationNotesDTO dto);

    @Mapping(target = "application", ignore = true)
    @Mapping(target = "applicationNotesId", ignore = true)
    void updateEntityFromDto(ApplicationNotesDTO dto, @MappingTarget ApplicationNotes entity);
}

