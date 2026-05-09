package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.exception.ServiceIllegalStateException;
import com.samwel.srlis.metadata.dto.OfficeDTO;
import com.samwel.srlis.metadata.entity.Catalogue;
import com.samwel.srlis.metadata.entity.Office;
import com.samwel.srlis.metadata.entity.Institution;
import com.samwel.srlis.metadata.entity.Street;
import com.samwel.srlis.metadata.mapper.OfficeMapper;
import com.samwel.srlis.metadata.mapper.StreetMapper;
import com.samwel.srlis.metadata.repository.OfficeRepository;
import com.samwel.srlis.metadata.repository.InstitutionRepository;
import com.samwel.srlis.metadata.repository.StreetRepository;
import com.samwel.srlis.metadata.service.OfficeService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@RequiredArgsConstructor
@Slf4j
public class OfficeServiceImpl implements OfficeService {

    private final OfficeRepository officeRepository;
    private final InstitutionRepository institutionRepository;
    private final OfficeMapper officeMapper;
    private final StreetMapper streetMapper;
    private final StreetRepository streetRepository;

    private Office findOfficeEntityById(Long id) {
        return officeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Office", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OfficeDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long institutionId) {
        // ... (standard pagination setup omitted) ...
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortField)); // Simplified Pageable
        Page<Office> officePage;

        if (institutionId != null) {
            List<Office> offices = officeRepository.findByInstitutionInstitutionId(institutionId);
            officePage = new PageImpl<>(offices, pageable, offices.size());
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            officePage = officeRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword, pageable);
        } else {
            officePage = officeRepository.findAll(pageable);
        }

        return officePage.map(officeMapper::toDto);
    }

    /**
     * @param id
     * @return
     */
    @Override
    public OfficeDTO getOfficeById(Long id) {
        return null;
    }

    @Override
    @Transactional
    public OfficeDTO createOffice(OfficeDTO officeDTO) {
        if (officeRepository.existsByName(officeDTO.getName())) {
            throw new ServiceIllegalStateException("Office with name '" + officeDTO.getName() + "' already exists.");
        }

        Office office = officeMapper.toEntity(officeDTO);

        if (officeDTO.getInstitutionId() != null) {
            Institution institution = institutionRepository.getReferenceById(officeDTO.getInstitutionId());
            office.setInstitution(institution);
        } else {
            throw new ServiceIllegalStateException("Office must be linked to an Institution.");
        }
        office.setStatus(com.samwel.srlis.workflow.entity.Service.Status.ACTIVE.getDisplayName());
        // Logic: Find the street using the streetId from the DTO, then assign it to the office
        Street street = streetRepository.findById(officeDTO.getStreetId())
                .orElseThrow(() -> new EntityNotFoundException("Street not found with ID: " + officeDTO.getStreetId()));
        office.setStreet(street);
        office.setStreetName(street.getName());
        office.setWardName(street.getWard().getName());
        Office savedOffice = officeRepository.save(office);
        log.info("Created new office with ID: {}", savedOffice.getOfficeId());
        return officeMapper.toDto(savedOffice);
    }

    /**
     * @param id
     * @param officeDTO
     * @return
     */
    @Override
    public OfficeDTO updateOffice(Long id, OfficeDTO officeDTO) {
        return null;
    }

    /**
     * @param id
     */
    @Override
    public void deleteOffice(Long id) {

    }

    // ... (Other standard CRUD methods updateOffice, deleteOffice, etc., would follow)

    @Override
    public List<OfficeDTO> getOfficesByInstitutionId(Long institutionId) {
        return officeMapper.toDtoList(officeRepository.findByInstitutionInstitutionId(institutionId));
    }

    @Override
    public List<OfficeDTO> findAllOffices() {
        return officeMapper.toDtoList(officeRepository.findAll());
    }
}