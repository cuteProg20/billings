package com.samwel.srlis.actor.mapper;

import com.samwel.srlis.actor.dto.SurveyorDTO;
import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface SurveyorMapper {

    // ── Entity → DTO ──────────────────────────────────────────────────────────

    @Mapping(source = "user.userId",   target = "userId")
    @Mapping(target = "userFullName",  ignore = true) // assembled at service layer
    SurveyorDTO toDTO(Surveyor surveyor);

    List<SurveyorDTO> toDTOList(List<Surveyor> surveyors);

    // ── DTO → Entity ──────────────────────────────────────────────────────────

    @Mapping(target = "surveyorId",         ignore = true)
    @Mapping(target = "registrationNumber", ignore = true)
    @Mapping(target = "user",               ignore = true)
    @Mapping(target = "licenses",           ignore = true)
    @Mapping(target = "certificates",       ignore = true)
    @Mapping(target = "cpdRecords",         ignore = true)
    @Mapping(target = "street",             ignore = true)
    @Mapping(target = "office",             ignore = true)
    Surveyor toEntity(SurveyorDTO dto);

    // ── Partial update (PATCH) ────────────────────────────────────────────────

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "surveyorId",         ignore = true)
    @Mapping(target = "registrationNumber", ignore = true)
    @Mapping(target = "user",               ignore = true)
    @Mapping(target = "licenses",           ignore = true)
    @Mapping(target = "certificates",       ignore = true)
    @Mapping(target = "cpdRecords",         ignore = true)
    @Mapping(target = "street",             ignore = true)
    @Mapping(target = "office",             ignore = true)
    void updateFromDTO(SurveyorDTO dto, @MappingTarget Surveyor surveyor);
}