package com.samwel.srlis.metadata.dto;

import com.samwel.srlis.metadata.entity.NumberSequence.Category;
import com.samwel.srlis.metadata.entity.NumberSequence.SequenceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NumberSequenceDTO {

    private Long sequenceId;
    private SequenceType sequenceType;
    private Category category;
    private String prefix;
    private String initialNumber;
    private String currentNumber;

    private Long licenseId;
}