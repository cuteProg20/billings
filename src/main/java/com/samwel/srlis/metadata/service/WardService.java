package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.WardDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WardService {

    WardDTO createWard(WardDTO wardDTO);

    WardDTO getWardById(Long wardId);

    WardDTO updateWard(Long wardId, WardDTO wardDTO);

    void deleteWard(Long wardId);

    List<WardDTO> getWardsByCouncilId(Long councilId);

    Page<WardDTO> searchWards(String searchTerm, Pageable pageable);

    /** Get all wards with pagination (for list page) */
    Page<WardDTO> getAllWards(Pageable pageable);

    /** Get all wards as simple list (for dropdowns in forms) */
    List<WardDTO> getAllWardsList();
}