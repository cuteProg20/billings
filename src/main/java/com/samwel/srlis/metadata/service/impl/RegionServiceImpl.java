package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.exception.ServiceIllegalStateException;
import com.samwel.srlis.metadata.dto.RegionDTO;
import com.samwel.srlis.metadata.entity.Region;
import com.samwel.srlis.metadata.mapper.RegionMapper;
import com.samwel.srlis.metadata.repository.RegionRepository;
import com.samwel.srlis.metadata.service.RegionService;
import com.samwel.srlis.metadata.utils.ReportUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegionServiceImpl implements RegionService {

    private final RegionRepository regionRepository;
    private final RegionMapper regionMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "regionCache")
    public Page<RegionDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortField).ascending() :
                Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Region> regionPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            regionPage = regionRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword, pageable);
        } else {
            regionPage = regionRepository.findAll(pageable);
        }

        return regionPage.map(regionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "regionCache", key = "#id")
    public RegionDTO getRegionById(Long id) {
        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Region", "id", id));
        return regionMapper.toDto(region);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "regionCache", allEntries = true)
    public RegionDTO createRegion(RegionDTO regionDTO) {
        if (regionRepository.existsByName(regionDTO.getName())) {
            throw new ServiceIllegalStateException("Region with name '" + regionDTO.getName() + "' already exists.");
        }
        Region region = regionMapper.toEntity(regionDTO);
        Region savedRegion = regionRepository.save(region);
        log.info("Created new region with ID: {}", savedRegion.getRegionId());
        return regionMapper.toDto(savedRegion);
    }

    @Override
    @Transactional
    @CachePut(cacheNames = "regionCache", key = "#region.regionId")
    public RegionDTO updateRegion(Long id, RegionDTO regionDTO) {
        Region existingRegion = regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Region", "id", id));

        if (regionDTO.getCode() != null && !regionDTO.getCode().equals(existingRegion.getCode()) && regionRepository.findByCode(regionDTO.getCode()).isPresent()) {
            throw new ServiceIllegalStateException("Code '" + regionDTO.getCode() + "' is already in use by another region.");
        }

        // Map DTO data onto existing entity (MapStruct update mappers preferred, but manual mapping here)
        existingRegion.setName(regionDTO.getName());
        existingRegion.setCode(regionDTO.getCode());

        Region updatedRegion = regionRepository.save(existingRegion);
        log.info("Updated region with ID: {}", id);
        return regionMapper.toDto(updatedRegion);
    }

    @Override
    @Transactional
    @CacheEvict(value = "regionCache", key = "#region.regionId")
    public void deleteRegion(Long id) {
        if (!regionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Region", "id", id);
        }
        regionRepository.deleteById(id);
        log.warn("Deleted region with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "regionCache")
    public List<RegionDTO> findAllRegions() {
        return regionMapper.toDtoList(regionRepository.findAll());
    }
}