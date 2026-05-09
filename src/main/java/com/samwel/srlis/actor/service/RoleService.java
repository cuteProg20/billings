package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.RoleDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;


public interface RoleService {
    Page<RoleDTO> getRoles(String searchTerm, Pageable pageable);
    RoleDTO createRole(RoleDTO roleDTO);
    RoleDTO getRoleById(Long roleId);
    RoleDTO updateRole(Long roleId, RoleDTO roleDTO);
    void deleteRole(Long roleId);
    List<RoleDTO> getAllRoles(); // For User assignment dropdown
    void addPermissionToRole(Long roleId, Long permissionId);
    void removePermissionFromRole(Long roleId, Long permissionId);
}