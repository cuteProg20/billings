package com.samwel.srlis.actor.mapper.junction;


import com.samwel.srlis.actor.dto.junction.PermissionResourceDTO;
import com.samwel.srlis.actor.entity.junction.PermissionResource;
import com.samwel.srlis.actor.entity.junction.PermissionResourceId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;


@Mapper(componentModel = "spring")
public interface PermissionResourceMapper {

    @Mappings({
            @Mapping(source = "permission.permissionId", target = "permissionId"),
            //@Mapping(source = "permission.permissionAction", target = "permissionAction"),
            @Mapping(source = "resource.resourceId", target = "resourceId"),
            @Mapping(source = "resource.name", target = "resourceName")
    })
    PermissionResourceDTO toDto(PermissionResource entity);

    @Mapping(source = "permissionId", target = "permissionId")
    @Mapping(source = "resourceId", target = "resourceId")
    PermissionResourceId toEntity(PermissionResourceDTO dto);
}
