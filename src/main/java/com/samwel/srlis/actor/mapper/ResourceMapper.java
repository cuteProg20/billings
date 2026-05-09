package com.samwel.srlis.actor.mapper;

import com.samwel.srlis.actor.dto.ResourceDTO;
import com.samwel.srlis.actor.entity.Resource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ResourceMapper {

    // Entity to DTO conversion
    ResourceDTO toDto(Resource entity);

    // DTO to Entity conversion
    @Mapping(target = "permissionResources", ignore = true) // Ignore inverse relationship on save
    Resource toEntity(ResourceDTO dto);

    // Bulk List conversion
    List<ResourceDTO> toDtoList(List<Resource> entities);
}
