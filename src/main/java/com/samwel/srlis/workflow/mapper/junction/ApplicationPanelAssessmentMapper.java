package com.samwel.srlis.workflow.mapper.junction;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.junction.ApplicationPanelAssessmentDto;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.junction.ApplicationPanelAssessment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface ApplicationPanelAssessmentMapper {

    @Mapping(target = "applicationId", source = "application.applicationId")
    ApplicationPanelAssessmentDto toDto(ApplicationPanelAssessment entity);
    @Mapping(target = "application", source = "application")  // Explicitly map the passed Application
    ApplicationPanelAssessment toEntity(ApplicationPanelAssessmentDto dto, Application application);
    List<ApplicationPanelAssessmentDto> toDtoList(List<ApplicationPanelAssessment> entities);
}