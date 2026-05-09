package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.InstitutionDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface InstitutionService {

    // Standard CRUD
    InstitutionDTO getInstitutionById(Long id);
    InstitutionDTO createInstitution(InstitutionDTO institutionDTO);
    InstitutionDTO updateInstitution(Long id, InstitutionDTO institutionDTO);
    void deleteInstitution(Long id);

    // Pagination and search for list view
    Page<InstitutionDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long councilId);

    // Specialized read by parent ID
    List<InstitutionDTO> getInstitutionsByCouncilId(Long councilId);
    List<InstitutionDTO> findAllInstitutions();
}