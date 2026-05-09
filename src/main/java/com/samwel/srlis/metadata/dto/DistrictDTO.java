package com.samwel.srlis.metadata.dto;

import com.samwel.srlis.metadata.entity.Region;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class DistrictDTO {

    private Long districtId;

    @NotBlank(message = "District name is required and cannot be empty")
    @Size(min = 2, max = 100, message = "District name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "District code is required and cannot be empty")
    @Size(min = 2, max = 15, message = "District code must be between 2 and 15 characters")
    private String code;

    private Long regionId;
    private String regionName;

    private List<OfficeDTO> councils;

}
