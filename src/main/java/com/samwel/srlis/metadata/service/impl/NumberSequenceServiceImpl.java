package com.samwel.srlis.metadata.service.impl;

import com.samwel.srlis.metadata.dto.NumberSequenceDTO;
import com.samwel.srlis.metadata.entity.NumberSequence;
import com.samwel.srlis.metadata.mapper.NumberSequenceMapper;
import com.samwel.srlis.metadata.repository.NumberSequenceRepository;
import com.samwel.srlis.metadata.service.NumberSequenceService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NumberSequenceServiceImpl implements NumberSequenceService {

    private final NumberSequenceRepository repository;
    private final NumberSequenceMapper mapper;

    @Override
    @Transactional
    public NumberSequenceDTO createNumberSequence(NumberSequenceDTO dto) {
        NumberSequence entity = mapper.toEntity(dto);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        NumberSequence saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public NumberSequenceDTO updateNumberSequence(Long id, NumberSequenceDTO dto) {
        NumberSequence existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("NumberSequence not found with id: " + id));

        // Update fields
        existing.setPrefix(dto.getPrefix());
        existing.setInitialNumber(dto.getInitialNumber());
        existing.setCurrentNumber(dto.getCurrentNumber());

        // Optionally update enums if provided
        if (dto.getSequenceType() != null) {
            existing.setSequenceType(dto.getSequenceType());
        }
        if (dto.getCategory() != null) {
            existing.setCategory(dto.getCategory());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        NumberSequence updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Override
    public NumberSequenceDTO getNumberSequenceById(Long id) {
        NumberSequence entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("NumberSequence not found with id: " + id));
        return mapper.toDto(entity);
    }

    @Override
    public List<NumberSequenceDTO> getAllNumberSequences() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteNumberSequence(Long id) {
        repository.deleteById(id);
    }

    @Override
    public NumberSequenceDTO findBySequenceType(String sequenceType) {
        NumberSequence.SequenceType typeEnum = NumberSequence.SequenceType.valueOf(sequenceType.toUpperCase());
        NumberSequence entity = repository.findBySequenceType(typeEnum)
                .orElseThrow(() -> new RuntimeException("No sequence found for type: " + sequenceType));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional
    public NumberSequence generateNextNumber(String sequenceType, String category) {
        NumberSequence.SequenceType typeEnum = NumberSequence.SequenceType.valueOf(sequenceType.toUpperCase());
        NumberSequence.Category categoryEnum = NumberSequence.Category.valueOf(category.toUpperCase());

        NumberSequence sequence = repository.findBySequenceTypeAndCategory(typeEnum, categoryEnum)
                .orElseThrow(() -> new RuntimeException("No sequence found for type: " + sequenceType));

        // Assuming currentNumber is stored as string, e.g., "001", "002", etc.
        String current = sequence.getCurrentNumber();
        int nextNum = Integer.parseInt(current) + 1;

        String nextNumber = String.format("%0" + current.length() + "d", nextNum);

        // Update current number
        sequence.setCurrentNumber(nextNumber);
        repository.save(sequence);

        // Return full number with prefix
        return sequence;
    }

    /**
     * @param pageable
     * @param search
     * @return
     */
    @Override
    public Page<NumberSequenceDTO> getAllPaginated(Pageable pageable, String search) {
        Specification<NumberSequence> spec = (root, query, cb) -> {
            if (search == null || search.trim().isEmpty()) {
                return null; // No filter applied
            }

            String pattern = "%" + search.trim().toLowerCase() + "%";

            List<Predicate> predicates = new ArrayList<>();

            // Search on sequenceType (enum stored as string)
            predicates.add(cb.like(cb.lower(root.get("sequenceType")), pattern));

            // Search on category (enum stored as string)
            predicates.add(cb.like(cb.lower(root.get("category")), pattern));

            // Search on prefix
            predicates.add(cb.like(cb.lower(root.get("prefix")), pattern));

            // Optional: Search on currentNumber and initialNumber (as strings)
            predicates.add(cb.like(cb.lower(root.get("currentNumber")), pattern));
            predicates.add(cb.like(cb.lower(root.get("initialNumber")), pattern));

            // Combine with OR
            return cb.or(predicates.toArray(new Predicate[0]));
        };

        // Fetch paginated results
        Page<NumberSequence> entityPage = repository.findAll(spec, pageable);

        // Map to DTO
        return entityPage.map(mapper::toDto);
    }
}