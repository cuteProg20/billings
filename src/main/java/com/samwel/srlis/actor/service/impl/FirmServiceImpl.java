package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.dto.FirmDTO;
import com.samwel.srlis.actor.entity.Firm;
import com.samwel.srlis.actor.mapper.FirmMapper;
import com.samwel.srlis.actor.repository.FirmRepository;
import com.samwel.srlis.actor.service.FirmService;
import com.samwel.srlis.metadata.repository.StreetRepository; // Required for FK relationship management
import com.samwel.srlis.metadata.entity.Street;
import com.samwel.srlis.core.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FirmServiceImpl implements FirmService {

    private final FirmRepository firmRepository;
    private final FirmMapper firmMapper;
    private final StreetRepository streetRepository;

    private static final String FIRM_NOT_FOUND = "Firm not found with ID: ";

    @Override
    @Transactional
    public FirmDTO createFirm(FirmDTO firmDTO) {
        Firm firm = firmMapper.toEntity(firmDTO);

        // Load and set the managed Street entity for the FK relationship
        if (firmDTO.getStreetId() != null) {
            Street street = streetRepository.findById(firmDTO.getStreetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Street", "id", firmDTO.getStreetId()));
            firm.setStreet(street);
        }
        firm.setStreet(streetRepository.findById(firmDTO.getStreetId()).orElseThrow(() -> new ResourceNotFoundException("Ward", "id", firmDTO.getStreetId())));

        firm.setCreatedAt(LocalDateTime.now());
        firm.setUpdatedAt(LocalDateTime.now());

        Firm savedFirm = firmRepository.save(firm);
        return firmMapper.toDto(savedFirm);
    }

    @Override
    @Transactional(readOnly = true)
    public FirmDTO getFirmById(Long firmId) {
        Firm firm = firmRepository.findById(firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Firm", "id", firmId));
        return firmMapper.toDto(firm);
    }

    @Override
    @Transactional
    public FirmDTO updateFirm(Long firmId, FirmDTO firmDTO) {
        Firm existingFirm = firmRepository.findById(firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Firm", "id", firmId));

        // 1. Map fields from DTO to existing Entity (handles most field updates)
        firmMapper.toEntity(firmDTO);

        // 2. Handle FK relationship update explicitly
        if (!firmId.equals(firmDTO.getStreetId())) {
            Street street = streetRepository.findById(firmDTO.getStreetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Street", "id", firmDTO.getStreetId()));
            //existingFirm.setStreet(street);
        }

        Firm updatedFirm = firmRepository.save(existingFirm);
        return firmMapper.toDto(updatedFirm);
    }

    // NOTE: The updateFirm method requires a custom mapping method in FirmMapper
    // to update the existing entity instance, not just return a new one.

    @Override
    @Transactional
    public void deleteFirm(Long firmId) {
        if (!firmRepository.existsById(firmId)) {
            throw new ResourceNotFoundException("Firm", "id", firmId);
        }
        firmRepository.deleteById(firmId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FirmDTO> getAllFirms() {
        return firmMapper.toDtoList(firmRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FirmDTO> searchFirms(String searchTerm, Pageable pageable) {
        String query = searchTerm == null ? "" : searchTerm;

        Page<Firm> firmPage = firmRepository.findByFirmNameContainingIgnoreCaseOrTinContainingIgnoreCaseOrEmailContainingIgnoreCase(
                query, query, query, pageable
        );

        return firmPage.map(firmMapper::toDto);
    }

}