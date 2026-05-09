package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.StreetDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StreetService {

    StreetDTO createStreet(StreetDTO streetDTO);

    StreetDTO getStreetByStreetId(Long streetId);

    StreetDTO updateStreet(Long streetId, StreetDTO streetDTO);

    void deleteStreet(Long streetId);

    List<StreetDTO> getStreetsByWardId(Long wardId);

    List<StreetDTO> getStreets();

    Page<StreetDTO> searchStreets(String searchTerm, Pageable pageable);

    /** Get all streets with pagination (for list page) */
    Page<StreetDTO> getAllStreets(Pageable pageable);

}