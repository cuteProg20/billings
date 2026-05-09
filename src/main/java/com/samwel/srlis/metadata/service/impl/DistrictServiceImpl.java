package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.exception.ServiceIllegalStateException;
import com.samwel.srlis.metadata.dto.DistrictDTO;
import com.samwel.srlis.metadata.entity.District;
import com.samwel.srlis.metadata.entity.Region;
import com.samwel.srlis.metadata.mapper.DistrictMapper;
import com.samwel.srlis.metadata.repository.DistrictRepository;
import com.samwel.srlis.metadata.repository.RegionRepository;
import com.samwel.srlis.metadata.service.DistrictService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistrictServiceImpl implements DistrictService {

    private final DistrictRepository districtRepository;
    private final RegionRepository regionRepository; // Dependency for setting FK
    private final DistrictMapper districtMapper;

    private District findDistrictEntityById(Long id) {
        return districtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("District", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DistrictDTO> findPaginatedAndFiltered(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long regionId) {
        // 1. Prepare Pagination and Sorting
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
        // Page numbers are typically 0-indexed in Spring Data JPA, adjust from 1-based UI:
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
        // 2. Build Dynamic Specification for Filtering
        Specification<District> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            // A. Filter by Keyword (Name or Code)
            if (StringUtils.hasText(keyword)) {
                String likeKeyword = "%" + keyword.toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likeKeyword);
                Predicate codePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), likeKeyword);
                // Combine Name OR Code predicate
                predicates.add(criteriaBuilder.or(namePredicate, codePredicate));
            }
            // B. Filter by Region ID
            if (regionId != null) {
                // Ensure the District entity has a 'region' field which itself has an 'id' field
                predicates.add(criteriaBuilder.equal(root.get("region").get("id"), regionId));
            }
            // Combine all predicates with AND
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        // 3. Execute Query with Specification and Pagination
        Page<District> districtPage = districtRepository.findAll(specification, pageable);
        // 4. Map Entity Page to DTO Page
        return districtPage.map(districtMapper::toDto);
    }
    /**
     * @param id
     * @return
     */
    @Override
    public DistrictDTO getDistrictById(Long id) {
        District district = districtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("District", "id", id) // ⬅️ Throws custom exception
                );
        return districtMapper.toDto(district);
    }

    @Override
    @Transactional
    public DistrictDTO createDistrict(DistrictDTO districtDTO) {
        if (districtRepository.existsByName(districtDTO.getName())) {
            throw new ServiceIllegalStateException(
                    "District with name '" + districtDTO.getName() + "' already exists.");
        }
        District district = districtMapper.toEntity(districtDTO);
        if (districtDTO.getRegionId() != null) {
            Region region = regionRepository.getReferenceById(districtDTO.getRegionId());
            district.setRegion(region);
        } else {
            throw new ServiceIllegalStateException("District must be linked to a Region.");
        }
        District savedDistrict = districtRepository.save(district);
        log.info("Created new district with ID: {}", savedDistrict.getDistrictId());
        return districtMapper.toDto(savedDistrict);
    }

    /**
     * @param id
     * @param districtDTO
     * @return
     */
    @Override
    public DistrictDTO updateDistrict(Long id, DistrictDTO districtDTO) {

        return null;
    }

    /**
     * @param id
     */
    @Override
    public void deleteDistrict(Long id) {

    }

    @Override
    public List<DistrictDTO> getDistrictsByRegionId(Long regionId) {
        return districtMapper.toDtoList(districtRepository.findByRegionRegionId(regionId));
    }

    /**
     * @param regionId
     * @param pageNo
     * @param pageSize
     * @param sortField
     * @param sortDir
     * @return
     */

    @Override
    public Page<DistrictDTO> findPaginatedByRegion(Long regionId, int pageNo, int pageSize, String sortField, String sortDir) {
        return null;
    }

    /**
     * @param pageNo
     * @param pageSize
     * @param sortField
     * @param sortDir
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public Page<DistrictDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
        Page<District> districtPage = districtRepository.findAll(pageable);

        return districtPage.map(districtMapper::toDto);
    }

    @Override
    public List<DistrictDTO> findByRegionId(Long regionId){
        List<District> districts = districtRepository.findByRegionRegionId(regionId);
        return districtMapper.toDtoList(districts);
    }

    @Override
    public List<DistrictDTO> getAllDistricts() {
        List<District> districts = districtRepository.findAll();
        return districtMapper.toDtoList(districts);
    }

    @Override
    public Page<DistrictDTO> findPaginated(
            int pageNo, int pageSize,
            String sortField, String sortDir,
            String search) {

        Pageable pageable = buildPageable(pageNo, pageSize, sortField, sortDir);
        return districtRepository
                .findAllWithSearch(search, pageable)
                .map(districtMapper::toDto);
    }

    @Override
    public Page<DistrictDTO> findPaginatedByRegion(
            Long regionId,
            int pageNo, int pageSize,
            String sortField, String sortDir,
            String search) {

        Pageable pageable = buildPageable(pageNo, pageSize, sortField, sortDir);
        return districtRepository
                .findByRegionWithSearch(regionId, search, pageable)
                .map(districtMapper::toDto);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Pageable buildPageable(int pageNo, int pageSize, String sortField, String sortDir) {
        // pageNo is 1-based from the UI → convert to 0-based for Spring
        int zeroBasedPage = Math.max(pageNo - 1, 0);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        return PageRequest.of(zeroBasedPage, pageSize, sort);
    }
}