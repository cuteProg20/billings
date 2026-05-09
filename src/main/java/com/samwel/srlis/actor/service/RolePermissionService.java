package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.junction.RolePermissionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RolePermissionService {

    Page<RolePermissionDTO> getAllLinks(Pageable pageable);
    RolePermissionDTO createLink(Long roleId, Long permissionId);
    void deleteLink(Long roleId, Long permissionId);
    RolePermissionDTO getLink(Long roleId, Long permissionId);
}