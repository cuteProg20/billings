package com.samwel.srlis.workflow.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.metadata.entity.Street;
import com.samwel.srlis.metadata.service.StreetService;
import com.samwel.srlis.workflow.dto.ProjectDTO;
import com.samwel.srlis.workflow.entity.Project;
import org.mapstruct.*;

@Mapper(
        config = MapStructConfig.class,           // ← this line uses your central config
        componentModel = "spring",                // optional – overridden by config anyway
        unmappedTargetPolicy = ReportingPolicy.IGNORE // optional – same
)
public interface ProjectMapper {

    // ────────────────────────────────────────────────
    // Entity → DTO
    // ────────────────────────────────────────────────
    @Mapping(target = "streetId", source = "street.streetId")
    @Mapping(target = "wardId", source = "street.ward.wardId")
    @Mapping(target = "councilId", source = "street.ward.council.councilId")
    @Mapping(target = "districtId", source = "street.ward.council.district.districtId")
    @Mapping(target = "regionId", source = "street.ward.council.district.region.regionId")
    @Mapping(target = "streetName", source = "street.name")
    @Mapping(target = "wardName", source = "street.ward.name")
    @Mapping(target = "councilName", source = "street.ward.council.name")
    @Mapping(target = "districtName", source = "street.ward.council.district.name")
    @Mapping(target = "regionName", source = "street.ward.council.district.region.name")
    @Mapping(target = "highValue", expression = "java(project.isHighValue())")
    @Mapping(target = "applicationId", source = "application.applicationId")
    ProjectDTO toDto(Project project);

    // ────────────────────────────────────────────────
    // DTO → Entity (create / full update)
    // ────────────────────────────────────────────────
    @Mapping(target = "street", ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Project toEntity(ProjectDTO dto);

    // ────────────────────────────────────────────────
    // DTO → Entity (partial update)
    // ────────────────────────────────────────────────
    @Mapping(target = "street", ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "projectId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntityFromDto(ProjectDTO dto, @MappingTarget Project entity);
}
