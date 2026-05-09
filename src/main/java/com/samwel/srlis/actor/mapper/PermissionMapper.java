package com.samwel.srlis.actor.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.actor.dto.PermissionDTO;
import com.samwel.srlis.actor.entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface PermissionMapper {
    @Mapping(target = "roleCount", expression = "java(permission.getRolePermissions() != null ? permission.getRolePermissions().size() : 0)")
    @Mapping(target = "roleNames", expression = "java(permission.getRolePermissions().stream().map(rp -> rp.getRole().getName()).toList())")

    PermissionDTO toDto(Permission permission);

    @Mapping(target = "rolePermissions", ignore = true)
    @Mapping(target = "roleNames", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Permission toEntity(PermissionDTO dto);
}
