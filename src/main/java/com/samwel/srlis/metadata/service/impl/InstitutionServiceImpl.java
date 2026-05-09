package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.core.exception.ServiceIllegalStateException;
import com.samwel.srlis.metadata.dto.InstitutionDTO;
import com.samwel.srlis.metadata.entity.Institution;
import com.samwel.srlis.metadata.entity.Council;
import com.samwel.srlis.metadata.entity.Street;
import com.samwel.srlis.metadata.mapper.InstitutionMapper;
import com.samwel.srlis.metadata.repository.InstitutionRepository;
import com.samwel.srlis.metadata.repository.CouncilRepository;
import com.samwel.srlis.metadata.repository.StreetRepository;
import com.samwel.srlis.metadata.service.InstitutionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;
    private final CouncilRepository councilRepository;
    private final InstitutionMapper institutionMapper;
    private final StreetRepository streetRepository;

    private Institution findInstitutionEntityById(Long id) {
        return institutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Institution", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InstitutionDTO> findPaginated(int pageNo, int pageSize, String sortField, String sortDir, String keyword, Long councilId) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortField).ascending() :
                Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Institution> institutionPage;

        if (councilId != null) {
            List<Institution> institutions = institutionRepository.findByStreetStreetId(councilId);
            institutionPage = new PageImpl<>(institutions, pageable, institutions.size());
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            institutionPage = institutionRepository.findByNameContainingIgnoreCaseOrTinContainingIgnoreCase(keyword, keyword, pageable);
        } else {
            institutionPage = institutionRepository.findAll(pageable);
        }

        return institutionPage.map(institutionMapper::toDto);
    }

    @Override
    @Transactional
    public InstitutionDTO createInstitution(InstitutionDTO institutionDTO) {
        if (institutionRepository.existsByName(institutionDTO.getName())) {
            throw new ServiceIllegalStateException("Institution with name '" + institutionDTO.getName() + "' already exists.");
        }

        Institution institution = institutionMapper.toEntity(institutionDTO);

        if (institutionDTO.getCouncilId() != null) {
            Street street = streetRepository.getReferenceById(institutionDTO.getCouncilId());
            institution.setStreet(street);
        } else {
            throw new ServiceIllegalStateException("Institution must be linked to a Council.");
        }

        Institution savedInstitution = institutionRepository.save(institution);
        log.info("Created new institution with ID: {}", savedInstitution.getInstitutionId());
        return institutionMapper.toDto(savedInstitution);
    }

    @Override
    @Transactional
    public InstitutionDTO updateInstitution(Long id, InstitutionDTO institutionDTO) {
        Institution existingInstitution = findInstitutionEntityById(id);
        // Note: For simplicity, update logic is manual. In a real app, MapStruct update mappers would be used.

        // Check uniqueness constraint on TIN if updated
        if (institutionDTO.getTin() != null && !institutionDTO.getTin().equals(existingInstitution.getTin()) && institutionRepository.findByTin(institutionDTO.getTin()).isPresent()) {
            throw new ServiceIllegalStateException("TIN '" + institutionDTO.getTin() + "' is already in use by another institution.");
        }

        existingInstitution.setName(institutionDTO.getName());
        existingInstitution.setTin(institutionDTO.getTin());
        existingInstitution.setBrela(institutionDTO.getBrela());
        existingInstitution.setBusinessLicense(institutionDTO.getBusinessLicense());

        // Update FK if provided (assuming the service checks if Council changed)
        if (institutionDTO.getCouncilId() != null && !institutionDTO.getCouncilId().equals(existingInstitution.getStreet().getStreetId())) {
            Street street = streetRepository.getReferenceById(institutionDTO.getCouncilId());
            existingInstitution.setStreet(street);
        }

        Institution updatedInstitution = institutionRepository.save(existingInstitution);
        log.info("Updated institution with ID: {}", id);
        return institutionMapper.toDto(updatedInstitution);
    }

    @Override
    @Transactional
    public void deleteInstitution(Long id) {
        if (!institutionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Institution", "id", id);
        }
        institutionRepository.deleteById(id);
        log.warn("Deleted institution with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public InstitutionDTO getInstitutionById(Long id) {
        return institutionMapper.toDto(findInstitutionEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstitutionDTO> getInstitutionsByCouncilId(Long councilId) {
        return institutionMapper.toDtoList(institutionRepository.findByStreetStreetId(councilId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstitutionDTO> findAllInstitutions() {
        return institutionMapper.toDtoList(institutionRepository.findAll());
    }
}