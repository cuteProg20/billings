package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.entity.junction.UserRole;
import com.samwel.srlis.actor.entity.junction.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    List<UserRole> findById_UserId(Long userId);
    List<UserRole> findById_RoleId(Long roleId);
    Optional<UserRole> findById_UserIdAndId_RoleId(Long userId, Long roleId);
}