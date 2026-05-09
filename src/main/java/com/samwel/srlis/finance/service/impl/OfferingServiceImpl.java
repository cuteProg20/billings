package com.samwel.srlis.finance.service.impl;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.finance.dto.OfferingDTO;
import com.samwel.srlis.finance.entity.Offering;
import com.samwel.srlis.finance.mapper.OfferingMapper;
import com.samwel.srlis.finance.repository.OfferingRepository;
import com.samwel.srlis.finance.service.OfferingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OfferingServiceImpl implements OfferingService {

    private final OfferingRepository offeringRepository;
    private final OfferingMapper offeringMapper;


    @Override
    @Transactional
    public OfferingDTO createOffering(OfferingDTO offeringDTO) {
        // 1. Convert DTO to Entity (Mapper ignores FeeStructure object, sets ID internally)
        Offering offering = offeringMapper.toEntity(offeringDTO);

        System.out.println(offeringDTO.getName());
        System.out.println(offeringDTO.getDescription());

        // 3. Save the Entity
        offering.setCreatedAt(LocalDateTime.now());
        offering.setUpdatedAt(LocalDateTime.now());
        Offering savedOffering = offeringRepository.save(offering);

        // 4. Convert saved Entity back to DTO and return
        return offeringMapper.toDto(savedOffering);
    }

    /**
     * Retrieves all Offerings and converts them to DTOs.
     */
    @Override
    @Transactional(readOnly = true)
    public List<OfferingDTO> findAllOfferings() {
        List<Offering> offerings = offeringRepository.findAll();
        return offeringMapper.toDtoList(offerings);
    }

    /**
     * Retrieves a single Offering by ID.
     */
    @Override
    @Transactional(readOnly = true)
    public OfferingDTO getOfferingById(Long offeringId) {
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Offering",
                        "ID",
                        offeringId         // fieldValue
                ));
        return offeringMapper.toDto(offering);
    }
}