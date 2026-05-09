package com.samwel.srlis.metadata.dto;

import lombok.Data;

import java.util.List;

@Data
public class CouncilDTO {
    private Long councilId;
    private String name;
    private String code;
    private Long districtId; // Foreign Key reference
    private String districtName; // Foreign Key reference
    private List<InstitutionDTO> institutions; // Child collection
}
