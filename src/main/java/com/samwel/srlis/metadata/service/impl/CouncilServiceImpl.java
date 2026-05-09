package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.exception.ServiceIllegalStateException;
import com.samwel.srlis.metadata.dto.CouncilDTO;
import com.samwel.srlis.metadata.entity.Council;
import com.samwel.srlis.metadata.entity.District;
import com.samwel.srlis.metadata.mapper.CouncilMapper;
import com.samwel.srlis.metadata.repository.CouncilRepository;
import com.samwel.srlis.metadata.repository.DistrictRepository;
import com.samwel.srlis.metadata.service.CouncilService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouncilServiceImpl implements CouncilService {

    private final CouncilRepository councilRepository;
    private final DistrictRepository districtRepository; // Dependency for setting FK
    private final CouncilMapper councilMapper;

    private Council findCouncilEntityById(Long id) {
        return councilRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Council", "id", id));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CouncilDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long districtId) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortField).ascending() :
                Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Council> councilPage;

        if (districtId != null) {
            List<Council> councils = councilRepository.findByDistrictDistrictId(districtId);
            councilPage = new PageImpl<>(councils, pageable, councils.size());
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            councilPage = councilRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword, pageable);
        } else {
            councilPage = councilRepository.findAll(pageable);
        }

        return councilPage.map(councilMapper::toDto);
    }

    /**
     * @param id
     * @return
     */
    @Override
    public CouncilDTO getCouncilById(Long id) {
        Optional<Council> councilOptional = councilRepository.findById(id);
        Council council = councilOptional.orElseThrow(() ->
                new ResourceNotFoundException("Council", "ID", id)
        );
        return councilMapper.toDto(council);
    }

    @Override
    @Transactional
    public CouncilDTO createCouncil(CouncilDTO councilDTO) {
        if (councilRepository.existsByName(councilDTO.getName())) {
            throw new ServiceIllegalStateException("Council with name '" + councilDTO.getName() + "' already exists.");
        }

        Council council = councilMapper.toEntity(councilDTO);

        if (councilDTO.getDistrictId() != null) {
            District district = districtRepository.getReferenceById(councilDTO.getDistrictId());
            council.setDistrict(district);
        } else {
            throw new ServiceIllegalStateException("Council must be linked to a District.");
        }

        Council savedCouncil = councilRepository.save(council);
        log.info("Created new council with ID: {}", savedCouncil.getCouncilId());
        return councilMapper.toDto(savedCouncil);
    }

    @Override
    // ... (Other CRUD/utility methods would follow)
    public List<CouncilDTO> getCouncilsByDistrictId(Long districtId) {
        return councilMapper.toDtoList(councilRepository.findByDistrictDistrictId(districtId));
    }

    /**
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<CouncilDTO> findAllCouncils() {
        List<Council> councils = councilRepository.findAll();
        return councilMapper.toDtoList(councils);
    }

    @Override
    public List<CouncilDTO> findByDistrictId(Long districtId) {
        // Finders rely on a repository method like: List<Council> findByDistrictId(Long districtId);
        List<Council> councils = councilRepository.findByDistrictDistrictId(districtId);
        return councilMapper.toDtoList(councils);
    }

    /**
     * @return
     */
    @Override
    public List<CouncilDTO> getAllCouncils() {
        return councilMapper.toDtoList(councilRepository.findAll());
    }
}