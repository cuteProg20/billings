package com.samwel.srlis.actor.mapper;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.actor.dto.RoleDTO;
import com.samwel.srlis.actor.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface RoleMapper {
    @Mapping(target = "permissionCount", expression = "java(role.getRolePermissions() != null ? role.getRolePermissions().size() : 0)")
    @Mapping(target = "serviceCount", expression = "java(role.getServiceRoles() != null ? role.getServiceRoles().size() : 0)")
    RoleDTO toDto(Role role);

    @Mapping(target = "rolePermissions", ignore = true)
    @Mapping(target = "serviceRoles", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Role toEntity(RoleDTO roleDto);
}
