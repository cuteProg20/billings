package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.CouncilDTO;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CouncilService {
    @Transactional(readOnly = true)
    Page<CouncilDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long districtId);

    CouncilDTO getCouncilById(Long id);
    CouncilDTO createCouncil(CouncilDTO councilDTO);
    List<CouncilDTO> getCouncilsByDistrictId(Long districtId);
    List<CouncilDTO> findAllCouncils();
    List<CouncilDTO> findByDistrictId(Long districtId);
    List<CouncilDTO>  getAllCouncils();
}