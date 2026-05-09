package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.actor.entity.Role;
import com.samwel.srlis.workflow.dto.junction.ServiceRoleDTO;
import com.samwel.srlis.workflow.entity.Service;
import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import com.samwel.srlis.workflow.entity.junction.ServiceRoleId;
import com.samwel.srlis.workflow.mapper.junction.ServiceRoleMapper;
import com.samwel.srlis.workflow.repository.ServiceRepository;
import com.samwel.srlis.actor.repository.RoleRepository;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.workflow.repository.ServiceRoleRepository;
import com.samwel.srlis.workflow.service.ServiceRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class ServiceRoleServiceImpl implements ServiceRoleService {

    private final ServiceRoleRepository serviceRoleRepository;
    private final ServiceRepository serviceRepository;
    private final RoleRepository roleRepository;
    private final ServiceRoleMapper serviceRoleMapper;

    private static final String RESOURCE_NAME = "ServiceRole Link";

    @Override
    @Transactional
    public ServiceRoleDTO createLink(Long serviceId, Long roleId) {
        log.info("Attempting to link Service ID {} and Role ID {}", serviceId, roleId);

        if (serviceRoleRepository.findById_ServiceIdAndId_RoleId(serviceId, roleId).isPresent()) {
            throw new IllegalArgumentException("Link already exists between Service " + serviceId + " and Role " + roleId);
        }

        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", "Id", serviceId));
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "Id", roleId));

        ServiceRoleId id = new ServiceRoleId(serviceId, roleId);
        ServiceRole link = ServiceRole.builder()
                .id(id)
                .service(service)
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();

        ServiceRole savedLink = serviceRoleRepository.save(link);
        log.info("Successfully linked Service {} and Role {}", serviceId, roleId);
        return serviceRoleMapper.toDto(savedLink);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRoleDTO> getLinksByServiceId(Long serviceId) {
        log.debug("Fetching all role links for Service ID: {}", serviceId);

        if (!serviceRepository.existsById(serviceId)) {
            throw new ResourceNotFoundException("Service", "Id", serviceId);
        }

        List<ServiceRole> links = serviceRoleRepository.findById_ServiceId(serviceId);

        return links.stream()
                .map(serviceRoleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteLink(Long serviceId, Long roleId) {
        ServiceRoleId id = new ServiceRoleId(serviceId, roleId);

        if (!serviceRoleRepository.existsById(id)) {
            log.warn("Attempted to delete non-existent link: S{} <-> R{}", serviceId, roleId);
            throw new ResourceNotFoundException(RESOURCE_NAME, "CompositeId", id.toString());
        }

        serviceRoleRepository.deleteById(id);
        log.info("Successfully deleted link between Service {} and Role {}", serviceId, roleId);
    }
}