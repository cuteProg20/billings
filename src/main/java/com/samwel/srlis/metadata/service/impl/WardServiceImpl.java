package com.samwel.srlis.metadata.service.impl;


import com.samwel.srlis.metadata.dto.WardDTO;
import com.samwel.srlis.metadata.entity.Ward;
import com.samwel.srlis.metadata.mapper.WardMapper;
import com.samwel.srlis.metadata.repository.CouncilRepository;
import com.samwel.srlis.metadata.repository.WardRepository;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.metadata.service.WardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class WardServiceImpl implements WardService {

    private final WardRepository wardRepository;
    private final WardMapper wardMapper;
    private final CouncilRepository councilRepository;

    @Override
    @Transactional
    public WardDTO createWard(WardDTO wardDTO) {
        Ward ward = wardMapper.toEntity(wardDTO);

        ward.setCouncil(councilRepository.getReferenceById(wardDTO.getCouncilId()));

        Ward savedWard = wardRepository.save(ward);
        return wardMapper.toDto(savedWard);
    }

    @Override
    @Transactional(readOnly = true)
    public WardDTO getWardById(Long wardId) {
        Ward ward = wardRepository.findById(wardId)
                .orElseThrow(() -> new ResourceNotFoundException("Ward", "id", wardId));
        return wardMapper.toDto(ward);
    }

    /**
     * @param wardId
     * @param wardDTO
     * @return
     */
    @Override
    public WardDTO updateWard(Long wardId, WardDTO wardDTO) {
        return null;
    }

    // NOTE: Update logic omitted for brevity

    @Override
    @Transactional
    public void deleteWard(Long wardId) {
        if (!wardRepository.existsById(wardId)) {
            throw new ResourceNotFoundException("Ward", "id", wardId);
        }
        wardRepository.deleteById(wardId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WardDTO> getWardsByCouncilId(Long councilId) {
        // Assuming findByCouncilCouncilIdOrderByNameAsc exists in WardRepository
        return wardMapper.toDtoList(wardRepository.findByCouncilCouncilIdOrderByNameAsc(councilId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WardDTO> searchWards(String searchTerm, Pageable pageable) {
        String query = searchTerm == null ? "" : searchTerm;

        Page<Ward> wardPage = wardRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                query, query, pageable
        );

        return wardPage.map(wardMapper::toDto);
    }

    @Override
    public Page<WardDTO> getAllWards(Pageable pageable) {
        log.info("Fetching all wards - pageable: {}", pageable);
        return wardRepository.findAll(pageable)
                .map(wardMapper::toDto); // adjust mapper as per your project
    }

    @Override
    public List<WardDTO> getAllWardsList() {
        log.info("Fetching all wards as list (for dropdowns)");
        return wardRepository.findAll(Sort.by("name").ascending())
                .stream()
                .map(wardMapper::toDto)
                .toList();
    }
}