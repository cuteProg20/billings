package com.samwel.srlis.compliance.mapper;

import com.samwel.srlis.compliance.dto.CPDRecordDto;
import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.*;
import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface CPDRecordMapper {

    // ── Entity → DTO (response population) ───────────────────────────────────
    @Mapping(source = "surveyor.surveyorId",            target = "surveyorId")
    @Mapping(source = "surveyor.fullName",       target = "surveyorFullName")
    @Mapping(source = "surveyor.licenseNumber",  target = "surveyorLicenseNumber")
    @Mapping(source = "approvedBy.fullNames",     target = "approvedByName")
    // createdAt, approvedAt, approvalStatus, activityTitle, provider, points,
    // activityDate, evidenceUrl — all map by name automatically
    CPDRecordDto toDto(CPDRecord entity);

    List<CPDRecordDto> toDtoList(List<CPDRecord> entities);

    // ── DTO → Entity (form binding → persist) ────────────────────────────────
    @Mapping(target = "surveyor",        ignore = true)   // resolved in service
    @Mapping(target = "approvedBy",      ignore = true)
    @Mapping(target = "approvalStatus",  ignore = true)   // always PENDING on create
    @Mapping(target = "approvedAt",      ignore = true)
    @Mapping(target = "createdAt",       ignore = true)
    @Mapping(target = "updatedAt",       ignore = true)
    @Mapping(target = "deletedAt",       ignore = true)
    CPDRecord toEntity(CPDRecordDto dto);

    // ── Partial update (review action) ───────────────────────────────────────
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "surveyor",        ignore = true)
    @Mapping(target = "approvedBy",      ignore = true)
    @Mapping(target = "createdAt",       ignore = true)
    @Mapping(target = "updatedAt",       ignore = true)
    @Mapping(target = "deletedAt",       ignore = true)
    void updateEntity(CPDRecordDto dto, @MappingTarget CPDRecord entity);
}
