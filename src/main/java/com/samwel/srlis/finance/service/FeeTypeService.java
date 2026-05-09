package com.samwel.srlis.finance.service;

import com.samwel.srlis.finance.dto.FeeTypeDTO;
import com.samwel.srlis.finance.entity.FeeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface FeeTypeService {
    Page<FeeTypeDTO> getFeeTypes(String searchTerm, Pageable pageable);
    FeeTypeDTO createFeeType(FeeTypeDTO feeTypeDTO);
    FeeTypeDTO getFeeTypeByGfsCode(String gfsCode);
    FeeTypeDTO updateFeeType(String gfsCode, FeeTypeDTO feeTypeDTO);
    void deleteFeeType(String gfsCode);
    List<FeeTypeDTO> getAllForDropdown();}