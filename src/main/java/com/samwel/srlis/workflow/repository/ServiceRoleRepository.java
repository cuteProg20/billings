package com.samwel.srlis.workflow.repository;

import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import com.samwel.srlis.workflow.entity.junction.ServiceRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRoleRepository extends JpaRepository<ServiceRole, ServiceRoleId> {

    List<ServiceRole> findById_ServiceId(Long serviceId);

    Optional<ServiceRole> findById_ServiceIdAndId_RoleId(Long serviceId, Long roleId);
}
