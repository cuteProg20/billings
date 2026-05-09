package com.samwel.srlis.actor.repository;

import com.samwel.srlis.actor.entity.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByName(String name);

    Page<Permission> findByNameContainingIgnoreCase(String name, Pageable pageable);
}