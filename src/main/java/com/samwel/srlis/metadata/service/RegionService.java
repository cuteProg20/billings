package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.RegionDTO;
import com.samwel.srlis.metadata.utils.ReportUtil;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface RegionService {
    Page<RegionDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword);
    RegionDTO getRegionById(Long id);
    RegionDTO createRegion(RegionDTO regionDTO);
    RegionDTO updateRegion(Long id, RegionDTO regionDTO);
    void deleteRegion(Long id);
    List<RegionDTO> findAllRegions(); // Simple listing for dropdowns/lookups
}