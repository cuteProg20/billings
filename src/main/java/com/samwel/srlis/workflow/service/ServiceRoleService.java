package com.samwel.srlis.workflow.service;

import com.samwel.srlis.workflow.dto.junction.ServiceRoleDTO;
import java.util.List;

public interface ServiceRoleService {

    ServiceRoleDTO createLink(Long serviceId, Long roleId);

    List<ServiceRoleDTO> getLinksByServiceId(Long serviceId);

    void deleteLink(Long serviceId, Long roleId);
}
