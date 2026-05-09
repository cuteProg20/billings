package com.samwel.srlis.actor.mapper.junction;

import com.samwel.srlis.actor.dto.junction.RolePermissionDTO;
import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface RolePermissionMapper {

    // --- toDto (Entity -> DTO) ---
    // Maps the fields from the nested RolePermissionId object
    @Mapping(target = "roleId", source = "id.roleId")
    @Mapping(target = "permissionId", source = "id.permissionId")

    // Maps the names from the actual entity objects (requires lazy loading)
    @Mapping(target = "roleName", source = "role.name")
    @Mapping(target = "permissionName", source = "permission.name")
    RolePermissionDTO toDto(RolePermission entity);

    // --- toEntity (DTO -> Entity) ---
    // Maps the primitive IDs back into the nested RolePermissionId object
    @Mapping(target = "id.roleId", source = "roleId")
    @Mapping(target = "id.permissionId", source = "permissionId")

    // Ignore the full entity objects and audit fields for creation
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "permission", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    RolePermission toEntity(RolePermissionDTO dto);
}