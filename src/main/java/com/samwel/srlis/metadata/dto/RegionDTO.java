package com.samwel.srlis.metadata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RegionDTO {
    private Long regionId;
    private String name;
    private String code;
    private List<DistrictDTO> districts; // Child collection
}
