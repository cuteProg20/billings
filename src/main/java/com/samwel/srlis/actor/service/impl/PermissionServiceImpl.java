package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.PermissionDTO;
import com.samwel.srlis.actor.entity.Permission;
import com.samwel.srlis.actor.mapper.PermissionMapper;
import com.samwel.srlis.actor.repository.PermissionRepository;
import com.samwel.srlis.actor.service.PermissionService;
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
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;
    private static final String RESOURCE_NAME = "Permission";

    @Override
    @Transactional(readOnly = true)
    public Page<PermissionDTO> getPermissions(String searchTerm, Pageable pageable) {
        log.info("Fetching Permissions. Search Term: '{}'", searchTerm);

        Page<Permission> permissionPage;
        String term = searchTerm != null ? "%" + searchTerm + "%" : "";

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            permissionPage = permissionRepository.findByNameContainingIgnoreCase(term, pageable);
        } else {
            permissionPage = permissionRepository.findAll(pageable);
        }

        return permissionPage.map(permissionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDTO> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PermissionDTO createPermission(PermissionDTO permissionDTO) {
        log.info("Attempting to create new permission: {}", permissionDTO.getName());
        if (permissionRepository.findByName(permissionDTO.getName()).isPresent()) {
            throw new IllegalArgumentException("Permission name must be unique: " + permissionDTO.getName());
        }

        Permission permission = permissionMapper.toEntity(permissionDTO);
        permission.setCreatedAt(LocalDateTime.now());
        Permission savedPermission = permissionRepository.save(permission);

        log.info("Permission created successfully with ID: {}", savedPermission.getPermissionId());

        return permissionMapper.toDto(savedPermission);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionDTO getPermissionById(Long permissionId) {
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", permissionId));
        return permissionMapper.toDto(permission);
    }

    @Override
    @Transactional
    public PermissionDTO updatePermission(Long permissionId, PermissionDTO permissionDTO) {
        log.info("Updating Permission with ID: {}", permissionId);

        Permission existingPermission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", permissionId));

        Permission updatedPermission = permissionMapper.toEntity(permissionDTO);

        // Preserve PK and audit fields
        updatedPermission.setPermissionId(permissionId);
        updatedPermission.setCreatedAt(existingPermission.getCreatedAt());
        updatedPermission.setUpdatedAt(LocalDateTime.now());

        return permissionMapper.toDto(permissionRepository.save(updatedPermission));
    }

    @Override
    @Transactional
    public void deletePermission(Long permissionId) {
        log.warn("Soft deleting Permission with ID: {}", permissionId);
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", permissionId));

        permission.setDeletedAt(LocalDateTime.now());
        permissionRepository.save(permission);
        log.info("Permission ID {} marked as deleted.", permissionId);
    }
}