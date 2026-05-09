package com.samwel.srlis.metadata.service.impl;


import com.samwel.srlis.metadata.dto.StreetDTO;
import com.samwel.srlis.metadata.entity.Street;
import com.samwel.srlis.metadata.entity.Ward;
import com.samwel.srlis.metadata.mapper.StreetMapper;
import com.samwel.srlis.metadata.repository.StreetRepository;
import com.samwel.srlis.metadata.repository.WardRepository; // Dependency for managing Ward FK
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.metadata.service.StreetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class StreetServiceImpl implements StreetService {

    private final StreetRepository streetRepository;
    private final StreetMapper streetMapper;
    private final WardRepository wardRepository; // Dependency for managing Ward FK

    @Override
    @Transactional
    public StreetDTO createStreet(StreetDTO streetDTO) {
        Street street = streetMapper.toEntity(streetDTO);

        if (streetDTO.getWardId() != null) {
            Ward ward = wardRepository.findById(streetDTO.getWardId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ward", "id", streetDTO.getWardId()));
            street.setWard(ward);
        }

        Street savedStreet = streetRepository.save(street);
        return streetMapper.toDto(savedStreet);
    }

    @Override
    @Transactional(readOnly = true)
    public StreetDTO getStreetByStreetId(Long streetId) {
        Street street = streetRepository.findById(streetId)
                .orElseThrow(() -> new ResourceNotFoundException("Street", "id", streetId));
        return streetMapper.toDto(street);
    }

    /**
     * @param streetId
     * @param streetDTO
     * @return
     */
    @Override
    public StreetDTO updateStreet(Long streetId, StreetDTO streetDTO) {
        return null;
    }

    // NOTE: Update logic omitted for brevity but follows the Firm update pattern.

    @Override
    @Transactional
    public void deleteStreet(Long streetId) {
        if (!streetRepository.existsById(streetId)) {
            throw new ResourceNotFoundException("Street", "id", streetId);
        }
        streetRepository.deleteById(streetId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StreetDTO> getStreetsByWardId(Long wardId) {
        // Assuming findByWardWardIdOrderByNameAsc exists in StreetRepository
        return streetMapper.toDtoList(streetRepository.findByWardWardIdOrderByNameAsc(wardId));
    }

    /**
     * @return
     */
    @Override
    public List<StreetDTO> getStreets() {
        return streetMapper.toDtoList(streetRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StreetDTO> searchStreets(String searchTerm, Pageable pageable) {
        String query = searchTerm == null ? "" : searchTerm;

        Page<Street> streetPage = streetRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                query, query, pageable
        );

        return streetPage.map(streetMapper::toDto);
    }

    @Override
    public Page<StreetDTO> getAllStreets(Pageable pageable) {
        log.info("Fetching all streets - pageable: {}", pageable);
        return streetRepository.findAll(pageable)
                .map(streetMapper::toDto);
    }
}