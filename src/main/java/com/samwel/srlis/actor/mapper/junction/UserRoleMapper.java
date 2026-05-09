package com.samwel.srlis.actor.mapper.junction;

import com.samwel.srlis.actor.dto.junction.UserRoleDTO;
import com.samwel.srlis.actor.entity.junction.UserRole;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface UserRoleMapper {

    // Maps the composite key fields
    @Mapping(target = "userId", source = "id.userId")
    @Mapping(target = "roleId", source = "id.roleId")

    // Maps display names
    @Mapping(target = "userName", source = "user.firstName")
    @Mapping(target = "roleName", source = "role.name")
    UserRoleDTO toDto(UserRole entity);

    // Maps primitive IDs back to the composite key object
    @Mapping(target = "id.userId", source = "userId")
    @Mapping(target = "id.roleId", source = "roleId")

    // Ignore the complex entity objects and audit fields for creation
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    UserRole toEntity(UserRoleDTO dto);
}