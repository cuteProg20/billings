package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.DistrictDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DistrictService {
    Page<DistrictDTO> findPaginatedAndFiltered(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long regionId);
    DistrictDTO getDistrictById(Long id);
    DistrictDTO createDistrict(DistrictDTO districtDTO);
    DistrictDTO updateDistrict(Long id, DistrictDTO districtDTO);
    void deleteDistrict(Long id);
    List<DistrictDTO> getDistrictsByRegionId(Long regionId);
    Page<DistrictDTO> findPaginatedByRegion(Long regionId, int pageNo, int pageSize, String sortField, String sortDir);
    Page<DistrictDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir);
    List<DistrictDTO> findByRegionId(Long regionId);
    List<DistrictDTO> getAllDistricts();
    Page<DistrictDTO> findPaginated(
            int pageNo, int pageSize,
            String sortField, String sortDir,
            String search);

    Page<DistrictDTO> findPaginatedByRegion(
            Long regionId,
            int pageNo, int pageSize,
            String sortField, String sortDir,
            String search);
}