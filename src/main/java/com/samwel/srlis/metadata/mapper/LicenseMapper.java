package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.actor.dto.SurveyorDTO;
import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.metadata.dto.LicenseDTO;
import com.samwel.srlis.metadata.entity.License;
import org.mapstruct.*;

import java.util.List;


@Mapper(
        config = MapStructConfig.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface LicenseMapper {

    @Mapping(target = "licenseNumber", source = "licenseNumber")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "statusDisplayName", source = "status.displayName")
    @Mapping(target = "userId", source = "surveyor.user.userId")
    @Mapping(target = "userFullName",  source = "surveyor.fullName")
    @Mapping(target = "applicationId", source = "application.applicationId")
    @Mapping(target = "applicationNumber", source = "surveyor.registrationNumber")
    @Mapping(target = "applicationServiceName", source = "application.service.name")
    @Mapping(target = "applicantName", source = "surveyor.fullName")
    @Mapping(target = "surveyorRegistrationNumber", source = "surveyor.registrationNumber")
    @Mapping(target = "numberSequenceId", source = "numberSequence.sequenceId")
    LicenseDTO toDto(License license);

    List<LicenseDTO> toDtoLists(List<License> licenses);


    @Mapping(target = "surveyor", ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "numberSequence", ignore = true)
    License toEntity(LicenseDTO dto);

    @Mapping(target = "surveyor", ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "numberSequence", ignore = true)
    void updateEntityFromDto(LicenseDTO dto, @MappingTarget License license);
}