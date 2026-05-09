package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.OfficeDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OfficeService {

    // Pagination and search for the main list view
    Page<OfficeDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long institutionId);

    // Standard CRUD
    OfficeDTO getOfficeById(Long id);
    OfficeDTO createOffice(OfficeDTO officeDTO);
    OfficeDTO updateOffice(Long id, OfficeDTO officeDTO);
    void deleteOffice(Long id);

    // Specialized read by parent ID
    List<OfficeDTO> getOfficesByInstitutionId(Long institutionId);
    List<OfficeDTO> findAllOffices();
}