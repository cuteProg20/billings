package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.actor.entity.junction.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
    List<RolePermission> findById_RoleId(Long roleId);
    List<RolePermission> findById_PermissionId(Long permissionId);
    Optional<RolePermission> findById_RoleIdAndId_PermissionId(Long roleId, Long permissionId);
}