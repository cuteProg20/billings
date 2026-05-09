package com.samwel.srlis.workflow.mapper.junction;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.junction.ServiceRoleDTO;
import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface ServiceRoleMapper {

    // --- toDto (Entity -> DTO) ---
    @Mapping(target = "serviceId", source = "id.serviceId")
    @Mapping(target = "roleId", source = "id.roleId")
    @Mapping(target = "serviceName", source = "service.name")
    @Mapping(target = "roleName", source = "role.name")
    ServiceRoleDTO toDto(ServiceRole entity);

    // --- toEntity (DTO -> Entity) ---
    // Maps the primitive IDs back into the nested ServiceRoleId object
    @Mapping(target = "id.serviceId", source = "serviceId")
    @Mapping(target = "id.roleId", source = "roleId")

    // Ignore the full entity objects and audit fields for creation
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "service", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ServiceRole toEntity(ServiceRoleDTO dto);
}
