package com.samwel.srlis.finance.service.impl;

import com.samwel.srlis.core.exception.ResourceNotFoundException;
import com.samwel.srlis.finance.dto.ProjectFeeDTO;
import com.samwel.srlis.finance.entity.ProjectFee;
import com.samwel.srlis.finance.repository.FeeTypeRepository; // assuming it exists
import com.samwel.srlis.finance.repository.ProjectFeeRepository;
import com.samwel.srlis.finance.service.ProjectFeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectFeeServiceImpl implements ProjectFeeService {

    private final ProjectFeeRepository projectFeeRepository;
    private final FeeTypeRepository feeTypeRepository;

    private ProjectFeeDTO toDto(ProjectFee entity) {
        return ProjectFeeDTO.builder()
                .projectFeeId(entity.getProjectFeeId())
                .minAmount(entity.getMinAmount())
                .maxAmount(entity.getMaxAmount())
                .rate(entity.getRate())
                .status(entity.getStatus().name())
                .feeTypeId(entity.getFeeType() != null ? entity.getFeeType().getGfsCode() : null)
                .build();
    }

    private ProjectFee toEntity(ProjectFeeDTO dto) {
        ProjectFee.ProjectFeeBuilder builder = ProjectFee.builder()
                .minAmount(dto.getMinAmount())
                .maxAmount(dto.getMaxAmount())
                .rate(dto.getRate());

        if (dto.getStatus() != null) {
            builder.status(ProjectFee.Status.valueOf(dto.getStatus()));
        }

        // If you need to set FeeType during create/update
        // You may want to fetch and set it here based on feeTypeGfccode
        // Example left as comment:
        // if (dto.getFeeTypeGfccode() != null) {
        //     FeeType feeType = feeTypeRepository.findByGfccode(dto.getFeeTypeGfccode())
        //             .orElseThrow(() -> new ResourceNotFoundException("FeeType not found"));
        //     builder.feeType(feeType);
        // }

        return builder.build();
    }

    @Override
    @Transactional
    public ProjectFeeDTO create(ProjectFeeDTO dto) {
        ProjectFee entity = toEntity(dto);

        entity.setFeeType(feeTypeRepository.findById(dto.getFeeTypeId()).orElse(null)) ;

        entity.setStatus(ProjectFee.Status.ACTIVE);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        entity = projectFeeRepository.save(entity);

        return toDto(entity);
    }

    @Override
    @Transactional
    public ProjectFeeDTO update(Long id, ProjectFeeDTO dto) {
        ProjectFee entity = projectFeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProjectFee not found with id: ", "ID",  id));

        entity.setMinAmount(dto.getMinAmount());
        entity.setMaxAmount(dto.getMaxAmount());
        entity.setRate(dto.getRate());
        if (dto.getStatus() != null) {
            entity.setStatus(ProjectFee.Status.valueOf(dto.getStatus()));
        }
        // Handle feeType update if required

        entity = projectFeeRepository.save(entity);
        return toDto(entity);
    }

    @Override
    public ProjectFeeDTO getById(Long id) {
        return projectFeeRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("ProjectFee not found with id: ", "ID" , id));
    }

    @Override
    public Page<ProjectFeeDTO> search(String feeTypeGfccode,
                                      Double minAmount,
                                      Double maxAmount,
                                      Double rate,
                                      String status,
                                      Pageable pageable) {

        Specification<ProjectFee> spec = Specification.allOf(
                withFeeTypeGfccode(feeTypeGfccode),
                withMinAmount(minAmount),
                withMaxAmount(maxAmount),
                withRate(rate),
                withStatus(status)
        );

        return projectFeeRepository.findAll(spec, pageable)
                .map(this::toDto);
    }

    @Override
    public List<ProjectFeeDTO> getAll() {
        return projectFeeRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!projectFeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("ProjectFee not found with id: " , "ID",  id);
        }
        projectFeeRepository.deleteById(id);
    }

    // Specifications for dynamic search
    private Specification<ProjectFee> withFeeTypeGfccode(String feeTypeGfccode) {
        return (root, query, cb) -> feeTypeGfccode == null || feeTypeGfccode.isBlank()
                ? null
                : cb.equal(root.get("feeType").get("gfccode"), feeTypeGfccode);
    }

    private Specification<ProjectFee> withMinAmount(Double minAmount) {
        return (root, query, cb) -> minAmount == null
                ? null
                : cb.equal(root.get("minAmount"), minAmount);
    }

    private Specification<ProjectFee> withMaxAmount(Double maxAmount) {
        return (root, query, cb) -> maxAmount == null
                ? null
                : cb.equal(root.get("maxAmount"), maxAmount);
    }

    private Specification<ProjectFee> withRate(Double rate) {
        return (root, query, cb) -> rate == null
                ? null
                : cb.equal(root.get("rate"), rate);
    }

    private Specification<ProjectFee> withStatus(String status) {
        return (root, query, cb) -> status == null || status.isBlank()
                ? null
                : cb.equal(root.get("status"), ProjectFee.Status.valueOf(status.toUpperCase()));
    }
}