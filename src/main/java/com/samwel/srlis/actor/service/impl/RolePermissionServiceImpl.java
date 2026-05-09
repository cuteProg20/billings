package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.junction.RolePermissionDTO;
import com.samwel.srlis.actor.entity.Role;
import com.samwel.srlis.actor.entity.Permission;
import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.actor.entity.junction.RolePermissionId;
import com.samwel.srlis.actor.mapper.junction.RolePermissionMapper;
import com.samwel.srlis.actor.repository.RolePermissionRepository;
import com.samwel.srlis.actor.repository.RoleRepository;
import com.samwel.srlis.actor.repository.PermissionRepository;
import com.samwel.srlis.actor.service.RolePermissionService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class RolePermissionServiceImpl implements RolePermissionService {

    private final RolePermissionRepository rolePermissionRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionMapper rolePermissionMapper;
    private static final String RESOURCE_NAME = "RolePermission Link";

    // ----------------------------------------------------------------------
    // 1. READ METHODS (GET)
    // ----------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Page<RolePermissionDTO> getAllLinks(Pageable pageable) {
        log.info("Fetching all RolePermission links with pagination.");
        return rolePermissionRepository.findAll(pageable).map(rolePermissionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public RolePermissionDTO getLink(Long roleId, Long permissionId) {
        RolePermissionId id = new RolePermissionId(roleId, permissionId);
        RolePermission link = rolePermissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "ID", id.toString()));
        return rolePermissionMapper.toDto(link);
    }


    // ----------------------------------------------------------------------
    // 2. CREATE METHOD (LINK)
    // ----------------------------------------------------------------------

    @Override
    @Transactional
    public RolePermissionDTO createLink(Long roleId, Long permissionId) {
        log.info("Attempting to create link between Role ID: {} and Permission ID: {}", roleId, permissionId);

        RolePermissionId id = new RolePermissionId(roleId, permissionId);

        // Check if link already exists
        if (rolePermissionRepository.existsById(id)) {
            log.warn("Creation failed: Link already exists between Role {} and Permission {}", roleId, permissionId);
            throw new IllegalArgumentException("Link already exists between Role " + roleId + " and Permission " + permissionId);
        }

        // Fetch FK entities and validate existence
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "Id", roleId));
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission", "Id", permissionId));

        // Create and save the junction entity
        RolePermission link = RolePermission.builder()
                .id(id)
                .role(role)
                .permission(permission)
                .createdAt(LocalDateTime.now())
                .build();

        RolePermission savedLink = rolePermissionRepository.save(link);
        log.info("Successfully created RolePermission link.");

        return rolePermissionMapper.toDto(savedLink);
    }


    // ----------------------------------------------------------------------
    // 3. DELETE METHOD (UNLINK)
    // ----------------------------------------------------------------------

    @Override
    @Transactional
    public void deleteLink(Long roleId, Long permissionId) {
        RolePermissionId id = new RolePermissionId(roleId, permissionId);
        log.warn("Deleting RolePermission link: Role:{} / Permission:{}", roleId, permissionId);

        if (!rolePermissionRepository.existsById(id)) {
            log.error("Deletion failed: Link not found for ID: {}", id);
            throw new ResourceNotFoundException(RESOURCE_NAME, "CompositeId", id.toString());
        }

        // Use deleteById which relies on the composite key
        rolePermissionRepository.deleteById(id);
        log.info("Successfully deleted RolePermission link.");
    }
}