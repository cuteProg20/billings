package com.samwel.srlis.finance.service;

import com.samwel.srlis.finance.dto.FeeStructureDTO;
import com.samwel.srlis.workflow.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface FeeStructureService {

    Page<FeeStructureDTO> getFeeStructures(String searchTerm, Pageable pageable);
    FeeStructureDTO createFeeStructure(FeeStructureDTO dto, Long processId);
    FeeStructureDTO getFeeStructureById(Long feeStructureId);
    FeeStructureDTO updateFeeStructure(FeeStructureDTO feeStructureDTO);
    void deleteFeeStructure(Long feeStructureId);
    List<FeeStructureDTO> getFeeStructuresByFeeType(String gfsCode);
}