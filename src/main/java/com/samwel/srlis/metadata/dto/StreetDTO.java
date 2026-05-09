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
public class StreetDTO {

    private Long streetId;
    private String name;
    private String code;

    private Long wardId;
    private String wardName;

    private String councilName;
    private Long councilId;

    private String districtName;
    private Long districtId;

    private String regionName;
    private Long regionId;
}