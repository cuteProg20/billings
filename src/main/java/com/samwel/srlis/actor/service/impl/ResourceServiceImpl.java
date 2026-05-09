// ResourceServiceImpl.java (Implementation)
package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.ResourceDTO;
import com.samwel.srlis.actor.entity.Resource;
import com.samwel.srlis.actor.mapper.ResourceMapper;
import com.samwel.srlis.actor.repository.ResourceRepository;
import com.samwel.srlis.actor.service.ResourceService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.exception.ServiceIllegalStateException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final ResourceMapper resourceMapper;

    private Resource findResourceEntityById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public ResourceDTO getResourceById(Long id) {
        return resourceMapper.toDto(findResourceEntityById(id));
    }

    @Override
    @Transactional
    public ResourceDTO createResource(ResourceDTO resourceDTO) {
        if (resourceRepository.existsByName(resourceDTO.getName())) {
            throw new ServiceIllegalStateException("Resource '" + resourceDTO.getName() + "' already exists.");
        }
        Resource resource = resourceMapper.toEntity(resourceDTO);
        Resource savedResource = resourceRepository.save(resource);
        log.info("Created new resource with ID: {}", savedResource.getResourceId());
        return resourceMapper.toDto(savedResource);
    }

    @Override
    @Transactional
    public ResourceDTO updateResource(Long id, ResourceDTO resourceDTO) {
        Resource existingResource = findResourceEntityById(id);

        // Check if name is changed and conflicts with another resource
        if (resourceDTO.getName() != null && !resourceDTO.getName().equals(existingResource.getName()) && resourceRepository.existsByName(resourceDTO.getName())) {
            throw new ServiceIllegalStateException("Resource name '" + resourceDTO.getName() + "' is already in use.");
        }

        // Manual update (as update mappers were not requested)
        existingResource.setName(resourceDTO.getName());
        existingResource.setDescription(resourceDTO.getDescription());

        Resource updatedResource = resourceRepository.save(existingResource);
        log.info("Updated resource with ID: {}", updatedResource.getResourceId());
        return resourceMapper.toDto(updatedResource);
    }

    @Override
    @Transactional
    public void deleteResource(Long id) {
        Resource resource = findResourceEntityById(id);
        resourceRepository.delete(resource);
        log.warn("Deleted resource with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResourceDTO> findPaginated(String search, Pageable pageable) {
        Page<Resource> resourcePage;

        if (search != null && !search.trim().isEmpty()) {
            resourcePage = resourceRepository.findByNameContainingIgnoreCase(search, pageable);
        } else {
            resourcePage = resourceRepository.findAll(pageable);
        }

        return resourcePage.map(resourceMapper::toDto);
    }
}