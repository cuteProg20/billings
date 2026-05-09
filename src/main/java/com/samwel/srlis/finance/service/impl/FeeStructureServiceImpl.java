package com.samwel.srlis.finance.service.impl;

import com.samwel.srlis.finance.dto.FeeStructureDTO;
import com.samwel.srlis.finance.entity.FeeStructure;
import com.samwel.srlis.finance.entity.FeeType;
import com.samwel.srlis.finance.entity.Offering;
import com.samwel.srlis.finance.repository.OfferingRepository;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.finance.mapper.FeeStructureMapper;
import com.samwel.srlis.finance.repository.FeeStructureRepository;
import com.samwel.srlis.finance.repository.FeeTypeRepository;
import com.samwel.srlis.workflow.repository.ProcessRepository;
import com.samwel.srlis.finance.service.FeeStructureService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeeStructureServiceImpl implements FeeStructureService {

    private final FeeStructureRepository feeStructureRepository;
    private final FeeTypeRepository feeTypeRepository;
    private final FeeStructureMapper feeStructureMapper;
    private final OfferingRepository offeringRepository;
    private static final String RESOURCE_NAME = "FeeStructure";

    @Override
    @Transactional(readOnly = true)
    public Page<FeeStructureDTO> getFeeStructures(String searchTerm, Pageable pageable) {
        log.info("Fetching FeeStructures. Search Term: '{}'", searchTerm);

        Page<FeeStructure> structurePage;
        boolean hasSearchTerm = searchTerm != null && !searchTerm.trim().isEmpty();

        if (hasSearchTerm) {
            try {
                // Attempt numeric search (for TZS/USD amounts)
                Double amount = Double.parseDouble(searchTerm);

                // Note: If you want to allow non-numeric search for other fields,
                // you'd combine these queries or use a Specification. Sticking to current logic:
                structurePage = feeStructureRepository.findByAmountTZSOrAmountUSD(amount, amount, pageable);
                log.debug("Executed numeric search for amount: {}", amount);

            } catch (NumberFormatException e) {
                // Handle case where search term is present but not a number (e.g., "invalid")
                // Since there are no other simple String search fields on FeeStructure,
                // we return an empty page or the default list.
                log.warn("Search term '{}' is not a valid number. Returning empty page.", searchTerm);
                structurePage = Page.empty(pageable); // Return empty page for non-numeric input
            }
        } else {
            // If searchTerm is null or empty, return all results with pagination/sorting
            structurePage = feeStructureRepository.findAll(pageable);
            log.debug("Returning all results (no search term).");
        }

        return structurePage.map(feeStructureMapper::toDto);
    }

    @Override
    @Transactional
    public FeeStructureDTO createFeeStructure(FeeStructureDTO dto, Long offeringId) { // ⬅️ NEW PARAMETER
        log.info("Attempting to create FeeStructure for FeeType: {}", dto.getFeeTypeGfccode());

        // Fetch FK entities for integrity
        FeeType feeType = feeTypeRepository.findById(dto.getFeeTypeGfccode())
                .orElseThrow(() -> new ResourceNotFoundException("FeeType", "GFSCode", dto.getFeeTypeGfccode()));

        // FIX: Use the explicitly passed processId parameter
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new ResourceNotFoundException("Offering", "Id", offeringId));

        // Map DTO to Entity
        FeeStructure structure = feeStructureMapper.toEntity(dto);

        // FIX: MANUALLY SET THE PROCESS OBJECT
        structure.setFeeType(feeType);
        structure.setOffering(offering);
        structure.setCreatedAt(LocalDateTime.now());
        structure.setUpdatedAt(LocalDateTime.now());

        FeeStructure savedStructure = feeStructureRepository.save(structure);
        return feeStructureMapper.toDto(savedStructure);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeeStructureDTO> getFeeStructuresByFeeType(String gfsCode) {
        log.info("Fetching FeeStructures by FeeType GFS Code: {}", gfsCode);
        return feeStructureRepository.findByFeeType_GfsCode(gfsCode).stream()
                .map(feeStructureMapper::toDto)
                .collect(Collectors.toList());
    }

    // ... (Other CRUD methods follow the standard pattern) ...

    @Override
    @Transactional(readOnly = true)
    public FeeStructureDTO getFeeStructureById(Long feeStructureId) {
        FeeStructure structure = feeStructureRepository.findById(feeStructureId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, "Id", feeStructureId));
        return feeStructureMapper.toDto(structure);
    }

    @Override
    @Transactional
    public FeeStructureDTO updateFeeStructure(FeeStructureDTO dto) {
        // Implementation omitted for brevity but follows the pattern of fetching and merging changes.
        return null;
    }

    @Override
    @Transactional
    public void deleteFeeStructure(Long feeStructureId) {
        // Implementation omitted for brevity but follows the soft delete pattern.
    }
}