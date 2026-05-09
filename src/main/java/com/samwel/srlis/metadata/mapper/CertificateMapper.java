package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.metadata.dto.CertificateDTO;
import com.samwel.srlis.metadata.entity.Certificate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import java.util.List;

@Mapper(
        config = MapStructConfig.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CertificateMapper {

    @Mapping(target = "status", source = "status")
    @Mapping(target = "statusDisplayName", source = "status.displayName")
    @Mapping(target = "applicationId", source = "application.applicationId")
    @Mapping(target = "applicationNumber", source = "application.applicationNumber")
    @Mapping(target = "surveyorId", source = "surveyor.surveyorId")
    @Mapping(target = "userFullName", source = "surveyor.fullName")
    @Mapping(target = "applicationServiceName", source = "application.service.name")
    @Mapping(target = "applicantName", source = "surveyor.fullName")
    @Mapping(target = "surveyorRegistrationNumber", source = "surveyor.registrationNumber")


    CertificateDTO toDto(Certificate certificate);
    List<CertificateDTO> toDtoList(List<Certificate> certificate);

    @Mapping(target = "application", ignore = true)
    @Mapping(target = "surveyor", ignore = true)
    @Mapping(target = "numberSequence", ignore = true)
    Certificate toEntity(CertificateDTO dto);

    @Mapping(target = "application", ignore = true)
    @Mapping(target = "surveyor", ignore = true)
    @Mapping(target = "numberSequence", ignore = true)

    void updateEntityFromDto(CertificateDTO dto, @MappingTarget Certificate certificate);
}