package com.samwel.srlis.finance.service.impl;

import com.samwel.srlis.finance.dto.FeeTypeDTO;
import com.samwel.srlis.finance.entity.FeeType;
import com.samwel.srlis.finance.mapper.FeeTypeMapper;
import com.samwel.srlis.finance.repository.FeeTypeRepository;
import com.samwel.srlis.finance.service.FeeTypeService;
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
public class FeeTypeServiceImpl implements FeeTypeService {

    private final FeeTypeRepository feeTypeRepository;
    private final FeeTypeMapper feeTypeMapper;
    private static final String RESOURCE_NAME = "FeeType";

    @Override
    @Transactional(readOnly = true)
    public Page<FeeTypeDTO> getFeeTypes(String searchTerm, Pageable pageable) {
        log.info("Fetching FeeTypes. Search Term: '{}'", searchTerm);

        Page<FeeType> feeTypePage;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            feeTypePage = feeTypeRepository.findByNameContainingIgnoreCase(searchTerm, pageable);
        } else {
            feeTypePage = feeTypeRepository.findAll(pageable);
        }

        return feeTypePage.map(feeTypeMapper::toDto);
    }

    @Override
    @Transactional
    public FeeTypeDTO createFeeType(FeeTypeDTO feeTypeDTO) {
        log.info("Attempting to create FeeType with GFS Code: {}", feeTypeDTO.getGfsCode());

        if (feeTypeRepository.findById(feeTypeDTO.getGfsCode()).isPresent()) {
            throw new IllegalArgumentException("FeeType GFS Code must be unique: " + feeTypeDTO.getGfsCode());
        }

        FeeType feeType = feeTypeMapper.toEntity(feeTypeDTO);
        feeType.setCreatedAt(LocalDateTime.now());

        FeeType savedFeeType = feeTypeRepository.save(feeType);
        log.info("FeeType created successfully with GFS Code: {}", savedFeeType.getGfsCode());

        return feeTypeMapper.toDto(savedFeeType);
    }

    @Override
    @Transactional(readOnly = true)
    public FeeTypeDTO getFeeTypeByGfsCode(String gfsCode) {
        FeeType feeType = feeTypeRepository.findById(gfsCode)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "GFSCode", gfsCode));

        return feeTypeMapper.toDto(feeType);
    }

    @Override
    @Transactional
    public FeeTypeDTO updateFeeType(String gfsCode, FeeTypeDTO feeTypeDTO) {
        log.info("Updating FeeType with GFS Code: {}", gfsCode);
        FeeType existingFeeType = feeTypeRepository.findById(gfsCode)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "GFSCode", gfsCode));

        FeeType updatedFeeType = feeTypeMapper.toEntity(feeTypeDTO);

        updatedFeeType.setGfsCode(gfsCode);
        updatedFeeType.setCreatedAt(existingFeeType.getCreatedAt());
        updatedFeeType.setUpdatedAt(LocalDateTime.now());

        return feeTypeMapper.toDto(feeTypeRepository.save(updatedFeeType));
    }

    @Override
    @Transactional
    public void deleteFeeType(String gfsCode) {
        log.warn("Soft deleting FeeType with GFS Code: {}", gfsCode);
        FeeType feeType = feeTypeRepository.findById(gfsCode)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "GFSCode", gfsCode));

        feeType.setDeletedAt(LocalDateTime.now());
        feeTypeRepository.save(feeType);
        log.info("FeeType {} marked as deleted.", gfsCode);
    }

    @Override
    public List<FeeTypeDTO> getAllForDropdown() {
        // Use this if you want only ACTIVE fee types in dropdown
        //return feeTypeRepository.findAllActiveForDropdown();
        // Or use this to include all (even inactive):
        return feeTypeRepository.findAllForDropdown();
    }
}