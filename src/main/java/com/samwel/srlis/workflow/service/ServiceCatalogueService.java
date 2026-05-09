package com.samwel.srlis.workflow.service;


import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.workflow.dto.ServiceDTO;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ServiceCatalogueService {

    Page<ServiceDTO> getServices(String searchTerm, Pageable pageable);

    ServiceDTO createService(ServiceDTO serviceDTO);

    ServiceDTO getServiceById(Long serviceId);

    ServiceDTO updateService(Long serviceId, ServiceDTO serviceDTO);

    void deleteService(Long serviceId);

    // Auxiliary method to manage the M:M link (Service-Role)
    void addRoleToService(Long serviceId, Long roleId);

    List<Service> getAllServices();

    Page<Service> getServices(Pageable pageable);
}