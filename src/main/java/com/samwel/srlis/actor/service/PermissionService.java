package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.PermissionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PermissionService {
    Page<PermissionDTO> getPermissions(String searchTerm, Pageable pageable);
    PermissionDTO createPermission(PermissionDTO permissionDTO);
    PermissionDTO getPermissionById(Long permissionId);
    PermissionDTO updatePermission(Long permissionId, PermissionDTO permissionDTO);
    void deletePermission(Long permissionId);
    List<PermissionDTO> getAllPermissions();
}