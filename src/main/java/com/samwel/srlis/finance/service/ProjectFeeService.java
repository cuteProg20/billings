package com.samwel.srlis.finance.service;

import com.samwel.srlis.finance.dto.ProjectFeeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProjectFeeService {

    ProjectFeeDTO create(ProjectFeeDTO dto);

    ProjectFeeDTO update(Long id, ProjectFeeDTO dto);

    ProjectFeeDTO getById(Long id);

    Page<ProjectFeeDTO> search(String feeTypeGfccode,
                               Double minAmount,
                               Double maxAmount,
                               Double rate,
                               String status,
                               Pageable pageable);

    List<ProjectFeeDTO> getAll();

    void delete(Long id);
}