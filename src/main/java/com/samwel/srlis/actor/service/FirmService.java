package com.samwel.srlis.actor.service;

import com.samwel.srlis.actor.dto.FirmDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FirmService {

    FirmDTO createFirm(FirmDTO firmDTO);

    FirmDTO getFirmById(Long firmId);

    FirmDTO updateFirm(Long firmId, FirmDTO firmDTO);

    void deleteFirm(Long firmId);

    List<FirmDTO> getAllFirms();

    /**
     * Finds Firms containing the search term in firmName, tin, or email, with pagination.
     */
    Page<FirmDTO> searchFirms(String searchTerm, Pageable pageable);

}