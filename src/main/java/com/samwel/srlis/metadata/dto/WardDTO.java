package com.samwel.srlis.metadata.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WardDTO {

    private Long wardId;
    private String name;
    private String code;

    // Parent relationship: Use ID of the Council
    private Long councilId;
    private String councilName;

    private String districtName;
    private Long districtId;

    private String regionName;
    private Long regionId;
}