package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.CatalogueDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CatalogueService {

    Page<CatalogueDTO> getCatalogues(String searchTerm, Pageable pageable);
    CatalogueDTO createCatalogue(CatalogueDTO catalogueDTO);
    CatalogueDTO getCatalogueByCode(String code);
    CatalogueDTO updateCatalogue(String code, CatalogueDTO catalogueDTO);

    void deleteCatalogue(String code);
}