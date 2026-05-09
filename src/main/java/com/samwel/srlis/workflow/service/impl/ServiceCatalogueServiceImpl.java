package com.samwel.srlis.workflow.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.core.exception.BusinessRuleException;
import com.samwel.srlis.workflow.dto.ServiceDTO;
import com.samwel.srlis.actor.entity.Role;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.mapper.ServiceMapper;
import com.samwel.srlis.actor.repository.RoleRepository;
import com.samwel.srlis.finance.entity.FeeStructure;
import com.samwel.srlis.metadata.entity.Catalogue;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.Service;
import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import com.samwel.srlis.workflow.entity.junction.ServiceRoleId;
import com.samwel.srlis.workflow.mapper.junction.ServiceRoleMapper;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import com.samwel.srlis.workflow.repository.ServiceRepository;
import com.samwel.srlis.workflow.repository.ProcessRepository;
import com.samwel.srlis.finance.repository.FeeStructureRepository;
import com.samwel.srlis.metadata.repository.CatalogueRepository;
import com.samwel.srlis.workflow.repository.ServiceRoleRepository;
import com.samwel.srlis.workflow.service.ServiceCatalogueService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class ServiceCatalogueServiceImpl implements ServiceCatalogueService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;
    private final UserRepository userRepository;

    // Repositories for FK integrity checks
    private final FeeStructureRepository feeStructureRepository;
    private final CatalogueRepository catalogueRepository;
    private final ProcessRepository processRepository;
    private final RoleRepository roleRepository;
    private final ServiceRoleRepository serviceRoleRepository;
    private final ApplicationRepository applicationRepository;

    private static final String RESOURCE_NAME = "Service";

    @Override
    @Transactional(readOnly = true)
    public Page<ServiceDTO> getServices(String searchTerm, Pageable pageable) {
        log.info("Fetching Services. Search Term: '{}'", searchTerm);

        Page<Service> servicePage;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            servicePage = serviceRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCatalogue_CodeContainingIgnoreCase(
                    searchTerm, searchTerm, searchTerm, pageable);
        } else {
            servicePage = serviceRepository.findAll(pageable);
        }

        return servicePage.map(serviceMapper::toDto);
    }

    @Override
    @Transactional
    public ServiceDTO createService(ServiceDTO serviceDTO) {
        log.info("Attempting to create new Service: {}", serviceDTO.getName());

        if (serviceRepository.findByNameContainingIgnoreCase(serviceDTO.getName()).isPresent()) {
            throw new IllegalArgumentException("Service name must be unique: " + serviceDTO.getName());
        }

        // Fetch FK entities and validate existence
        FeeStructure feeStructure = feeStructureRepository.findById(serviceDTO.getFeeStructureId())
                .orElseThrow(() -> new ResourceNotFoundException("FeeStructure", "Id", serviceDTO.getFeeStructureId()));
        Catalogue catalogue = catalogueRepository.findById(serviceDTO.getCatalogueCode())
                .orElseThrow(() -> new ResourceNotFoundException("Catalogue", "Code", serviceDTO.getCatalogueCode()));
        Process process = processRepository.findById(serviceDTO.getProcessId())
                .orElseThrow(() -> new ResourceNotFoundException("Process", "Id", serviceDTO.getProcessId()));

        Service service = serviceMapper.toEntity(serviceDTO);
        service.setFeeStructure(feeStructure);
        service.setCatalogue(catalogue);
        service.setProcess(process);
        service.setCreatedAt(LocalDateTime.now());
        service.setUpdatedAt(LocalDateTime.now());
        service.setName(serviceDTO.getName().toUpperCase());
        service.setDescription(serviceDTO.getDescription().toUpperCase());
        service.setStatus(Service.Status.ACTIVE.getDisplayName());
        Service savedService = serviceRepository.save(service);
        service.setBaseFee(feeStructure.getAmountTZS());
        log.info("Service created successfully with ID: {}", savedService.getServiceId());

        return serviceMapper.toDto(savedService);
    }

    @Override
    @Transactional
    public void addRoleToService(Long serviceId, Long roleId) {
        log.info("Linking Service ID {} to Role ID {}", serviceId, roleId);

        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", serviceId));
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "Id", roleId));

        ServiceRoleId id = new ServiceRoleId(serviceId, roleId);

        if (serviceRoleRepository.existsById(id)) {
            throw new IllegalArgumentException("Role " + roleId + " is already linked to Service " + serviceId);
        }

        ServiceRole link = ServiceRole.builder()
                .id(id)
                .service(service)
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();

        serviceRoleRepository.save(link);
        log.info("Successfully created ServiceRole link.");
    }

    // ... (Other CRUD methods follow standard pattern) ...

    @Override
    @Transactional(readOnly = true)
    public ServiceDTO getServiceById(Long serviceId) {
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", serviceId));
        return serviceMapper.toDto(service);
    }

    @Override
    @Transactional
    public ServiceDTO updateService(Long serviceId, ServiceDTO serviceDTO) {
        log.info("Updating Service with ID: {}", serviceId);

        Service existingService = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", serviceId));

        // Note: For update, you must fetch and set FK entities if they change,
        // or ensure the mapper handles setting only the ID.

        Service updatedService = serviceMapper.toEntity(serviceDTO);

        updatedService.setServiceId(serviceId);
        updatedService.setCreatedAt(existingService.getCreatedAt());
        updatedService.setUpdatedAt(LocalDateTime.now());

        return serviceMapper.toDto(serviceRepository.save(updatedService));
    }

    @Override
    @Transactional
    public void deleteService(Long serviceId) {
        log.warn("Soft deleting Service with ID: {}", serviceId);
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", serviceId));

        service.setDeletedAt(LocalDateTime.now());
        serviceRepository.save(service);
        log.info("Service ID {} marked as deleted.", serviceId);
    }

    @Override
    @Transactional
    public List<Service> getAllServices() {
        return serviceRepository.findAll();
    }

    @Override
    public Page<Service> getServices(Pageable pageable) {
        // Prevent null Pageable (defensive)
        if (pageable == null) {
            pageable = PageRequest.of(0, 20);
        }
        return serviceRepository.findAll(pageable);
    }

}