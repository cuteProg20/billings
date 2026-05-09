package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.RoleDTO;
import com.samwel.srlis.actor.entity.Permission;
import com.samwel.srlis.actor.entity.Role;
import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.actor.entity.junction.RolePermissionId;
import com.samwel.srlis.actor.mapper.RoleMapper;
import com.samwel.srlis.actor.repository.PermissionRepository;
import com.samwel.srlis.actor.repository.RolePermissionRepository;
import com.samwel.srlis.actor.repository.RoleRepository;
import com.samwel.srlis.actor.service.RoleService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final RoleMapper roleMapper;
    private static final String RESOURCE_NAME = "Role";

    @Override
    @Transactional(readOnly = true)
    public Page<RoleDTO> getRoles(String searchTerm, Pageable pageable) {
        // ... (implementation remains the same) ...
        Page<Role> rolePage;
        String term = searchTerm != null ? "%" + searchTerm + "%" : "";

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            rolePage = roleRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    term, term, pageable);
        } else {
            rolePage = roleRepository.findAll(pageable);
        }

        return rolePage.map(roleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(roleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoleDTO createRole(RoleDTO roleDTO) {
        // ... (implementation remains the same) ...
        log.info("Attempting to create new role: {}", roleDTO.getName());
        if (roleRepository.findByName(roleDTO.getName()).isPresent()) {
            throw new IllegalArgumentException("Role name must be unique: " + roleDTO.getName());
        }

        Role role = roleMapper.toEntity(roleDTO);
        role.setCreatedAt(LocalDateTime.now());
        role.setName(roleDTO.getName().toUpperCase());
        Role savedRole = roleRepository.save(role);
        log.info("Role created successfully with ID: {}", savedRole.getRoleId());

        return roleMapper.toDto(savedRole);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleDTO getRoleById(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", roleId));
        return roleMapper.toDto(role);
    }

    @Override
    @Transactional
    public RoleDTO updateRole(Long roleId, RoleDTO roleDTO) {
        log.info("Updating Role with ID: {}", roleId);
        // ... (standard update implementation) ...
        Role existingRole = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", roleId));

        Role updatedRole = roleMapper.toEntity(roleDTO);

        updatedRole.setRoleId(roleId);
        updatedRole.setCreatedAt(existingRole.getCreatedAt());
        updatedRole.setUpdatedAt(LocalDateTime.now());

        return roleMapper.toDto(roleRepository.save(updatedRole));
    }

    @Override
    @Transactional
    public void deleteRole(Long roleId) {
        log.warn("Soft deleting Role with ID: {}", roleId);
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", roleId));

        role.setDeletedAt(LocalDateTime.now());
        roleRepository.save(role);
    }

    // M:M Link Management Implementation
    @Override
    @Transactional
    public void addPermissionToRole(Long roleId, Long permissionId) {
        log.info("Linking Role {} to Permission {}", roleId, permissionId);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", roleId));
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission", "Id", permissionId));

        RolePermissionId id = new RolePermissionId(roleId, permissionId);

        if (rolePermissionRepository.existsById(id)) {
            throw new IllegalArgumentException("Permission is already linked to this Role.");
        }

        RolePermission link = RolePermission.builder()
                .id(id)
                .role(role)
                .permission(permission)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        rolePermissionRepository.save(link);
        log.info("Successfully linked Permission {} to Role {}.", permissionId, roleId);
    }

    @Override
    @Transactional
    public void removePermissionFromRole(Long roleId, Long permissionId) {
        RolePermissionId id = new RolePermissionId(roleId, permissionId);

        if (!rolePermissionRepository.existsById(id)) {
            throw new ResourceNotFoundException("RolePermission Link", "CompositeId", id.toString());
        }

        rolePermissionRepository.deleteById(id);
        log.info("Successfully unlinked Permission {} from Role {}.", permissionId, roleId);
    }
}