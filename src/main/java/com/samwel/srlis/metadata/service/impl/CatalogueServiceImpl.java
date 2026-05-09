package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.metadata.dto.CatalogueDTO;
import com.samwel.srlis.metadata.entity.Catalogue;
import com.samwel.srlis.metadata.mapper.CatalogueMapper;
import com.samwel.srlis.metadata.repository.CatalogueRepository;
import com.samwel.srlis.metadata.service.CatalogueService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogueServiceImpl implements CatalogueService {

    private final CatalogueRepository catalogueRepository;
    private final CatalogueMapper catalogueMapper;
    private static final String RESOURCE_NAME = "Catalogue";

    @Override
    @Transactional(readOnly = true)
    public Page<CatalogueDTO> getCatalogues(String searchTerm, Pageable pageable) {
        log.info("Fetching Catalogues. Search Term: '{}', Page: {}", searchTerm, pageable.getPageNumber());

        Page<Catalogue> cataloguePage;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Search by Name or Code
            cataloguePage = catalogueRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                    searchTerm, searchTerm, pageable);
        } else {
            cataloguePage = catalogueRepository.findAll(pageable);
        }

        return cataloguePage.map(catalogueMapper::toDto);
    }

    @Override
    @Transactional
    public CatalogueDTO createCatalogue(CatalogueDTO catalogueDTO) {
        log.info("Attempting to create new Catalogue with Code: {}", catalogueDTO.getCode());

        if (catalogueRepository.findById(catalogueDTO.getCode()).isPresent()) {
            throw new IllegalArgumentException("Catalogue Code must be unique: " + catalogueDTO.getCode());
        }
        if (catalogueRepository.findByName(catalogueDTO.getName()).isPresent()) {
            throw new IllegalArgumentException("Catalogue Name must be unique: " + catalogueDTO.getName());
        }


        Catalogue catalogue = catalogueMapper.toEntity(catalogueDTO);
        catalogue.setCreatedAt(LocalDateTime.now());

        catalogue.setName(catalogueDTO.getName());
        catalogue.setCode(catalogueDTO.getCode());
        catalogue.setDescription(catalogueDTO.getDescription());
        catalogue.setUpdatedAt(LocalDateTime.now());

        catalogue.setStatus(Boolean.TRUE.toString());

        Catalogue savedCatalogue = catalogueRepository.save(catalogue);
        log.info("Catalogue created successfully with Code: {}", savedCatalogue.getCode());

        return catalogueMapper.toDto(savedCatalogue);
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogueDTO getCatalogueByCode(String code) {
        Catalogue catalogue = catalogueRepository.findById(code)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Code", code));

        return catalogueMapper.toDto(catalogue);
    }

    @Override
    @Transactional
    public CatalogueDTO updateCatalogue(String code, CatalogueDTO catalogueDTO) {
        log.info("Updating Catalogue with Code: {}", code);
        Catalogue existingCatalogue = catalogueRepository.findById(code)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Code", code));

        // Use MapStruct to map DTO fields to a new entity
        Catalogue updatedCatalogue = catalogueMapper.toEntity(catalogueDTO);

        // Preserve PK and audit fields
        updatedCatalogue.setCode(code);
        updatedCatalogue.setCreatedAt(existingCatalogue.getCreatedAt());
        updatedCatalogue.setUpdatedAt(LocalDateTime.now());

        return catalogueMapper.toDto(catalogueRepository.save(updatedCatalogue));
    }

    @Override
    @Transactional
    public void deleteCatalogue(String code) {
        log.warn("Soft deleting Catalogue with Code: {}", code);
        Catalogue catalogue = catalogueRepository.findById(code)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Code", code));

        catalogue.setDeletedAt(LocalDateTime.now());
        catalogueRepository.save(catalogue);
        log.info("Catalogue {} marked as deleted.", code);
    }
}
