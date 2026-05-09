package com.samwel.srlis.metadata.service;

import com.samwel.srlis.metadata.dto.NumberSequenceDTO;
import com.samwel.srlis.metadata.entity.NumberSequence;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NumberSequenceService {

    NumberSequenceDTO createNumberSequence(NumberSequenceDTO dto);

    NumberSequenceDTO updateNumberSequence(Long id, NumberSequenceDTO dto);

    NumberSequenceDTO getNumberSequenceById(Long id);

    List<NumberSequenceDTO> getAllNumberSequences();

    void deleteNumberSequence(Long id);

    // Optional: Get sequence by type (useful for generating next number)
    NumberSequenceDTO findBySequenceType(String sequenceType);

    NumberSequence generateNextNumber(String sequenceType, String category);

    Page<NumberSequenceDTO> getAllPaginated(Pageable pageable, String search);
}