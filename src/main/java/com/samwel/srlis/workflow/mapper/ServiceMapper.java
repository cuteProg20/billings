package com.samwel.srlis.workflow.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.entity.FeeStructure;
import com.samwel.srlis.finance.entity.Offering;
import com.samwel.srlis.workflow.dto.ServiceDTO;
import com.samwel.srlis.workflow.entity.Service;
import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = MapStructConfig.class)
public interface ServiceMapper {

    @Mapping(target = "feeStructureId", source = "feeStructure.feeStructureId")
    @Mapping(target = "catalogueCode", source = "catalogue.code")
    @Mapping(target = "catalogueName", source = "catalogue.name")
    @Mapping(target = "rolesNames", source = "serviceRoles")
    @Mapping(target = "processId", source = "process.processId")
    @Mapping(target = "processName", source = "process.displayName")
    @Mapping(target = "serviceStructure", source = "feeStructure.offering.name")
    @Mapping(target = "roleCount", source = "serviceRoles", qualifiedByName = "calculateRoleCount")
    ServiceDTO toDto(Service service);

    @Named("calculateRoleCount")
    default int calculateRoleCount(Set<ServiceRole> serviceRoles) {
        return (serviceRoles != null) ? serviceRoles.size() : 0;
    }

    @Mapping(target = "catalogue.code", source = "catalogueCode")
    @Mapping(target = "process.processId", source = "processId")


    @Mapping(target = "serviceRoles", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    Service toEntity(ServiceDTO dto);

    default List<String> mapRoleNames(Set<ServiceRole> serviceRoles) {
        if (serviceRoles == null || serviceRoles.isEmpty()) {
            return Collections.emptyList();
        }
        return serviceRoles.stream()
                .map(sr -> sr.getRole() != null ? sr.getRole().getName() : "")
                .filter(name -> !name.isBlank())
                .sorted()
                .toList();  // or .collect(Collectors.toList())
    }
}
