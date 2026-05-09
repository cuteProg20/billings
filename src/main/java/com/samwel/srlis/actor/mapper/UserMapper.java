package com.samwel.srlis.actor.mapper;

import com.samwel.srlis.actor.dto.UserDTO;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface UserMapper {

    // ── Entity → DTO ──────────────────────────────────────────────────────────

    @Mapping(
            target = "roleNames",
            expression = "java(user.getUserRoles() == null ? java.util.Collections.emptyList() : " +
                    "user.getUserRoles().stream().map(ur -> ur.getRole().getName()).toList())"
    )
    @Mapping(
            target = "permissionNames",
            expression = "java(user.getUserRoles() == null ? java.util.Collections.emptyList() : " +
                    "user.getUserRoles().stream()" +
                    ".flatMap(ur -> ur.getRole().getRolePermissions().stream())" +
                    ".map(rp -> rp.getPermission().getName())" +
                    ".distinct().toList())"
    )
    @Mapping(
            target = "roleCount",
            expression = "java(user.getUserRoles() != null ? user.getUserRoles().size() : 0)"
    )
    @Mapping(
            target = "applicationCount",
            expression = "java(user.getCreatedApplications() != null ? user.getCreatedApplications().size() : 0)"
    )
    UserDTO toDTO(User user);

    List<UserDTO> toDTOList(List<User> users);

    // ── DTO → Entity ──────────────────────────────────────────────────────────

    @Mapping(target = "passwordHash",        ignore = true)
    @Mapping(target = "userRoles",           ignore = true)
    @Mapping(target = "fines",               ignore = true)
    @Mapping(target = "createdApplications", ignore = true)
    @Mapping(target = "surveyor",            ignore = true)
    @Mapping(target = "roleNames",           ignore = true)
    @Mapping(target = "permissionNames",     ignore = true)
    @Mapping(target = "createdAt",           ignore = true)
    @Mapping(target = "updatedAt",           ignore = true)
    @Mapping(target = "deletedAt",           ignore = true)
    User toEntity(UserDTO dto);

    // ── Partial update (PATCH) ─────────────────────────────────────────────────

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "passwordHash",        ignore = true)
    @Mapping(target = "userRoles",           ignore = true)
    @Mapping(target = "fines",               ignore = true)
    @Mapping(target = "createdApplications", ignore = true)
    @Mapping(target = "surveyor",            ignore = true)
    @Mapping(target = "roleNames",           ignore = true)
    @Mapping(target = "permissionNames",     ignore = true)
    @Mapping(target = "createdAt",           ignore = true)
    @Mapping(target = "updatedAt",           ignore = true)
    @Mapping(target = "deletedAt",           ignore = true)
    void updateFromDTO(UserDTO dto, @MappingTarget User user);
}