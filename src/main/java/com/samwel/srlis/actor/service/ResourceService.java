// ResourceService.java (Interface)
package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.ResourceDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ResourceService {
    ResourceDTO getResourceById(Long id);
    ResourceDTO createResource(ResourceDTO resourceDTO);
    ResourceDTO updateResource(Long id, ResourceDTO resourceDTO);
    void deleteResource(Long id);

    Page<ResourceDTO> findPaginated(String search, Pageable pageable);
}