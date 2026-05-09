package com.samwel.srlis.metadata.dto;


import lombok.Data;

@Data
public class OfficeDTO {
    private Long officeId;
    private String name;
    private String code;
    private String status;
    private Long institutionId;
    private String institutionName;

    private Long regionId;      // ADD THIS
    private String regionName;

    private Long districtId;    // ADD THIS
    private String districtName;

    private Long councilId;     // ADD THIS
    private String councilName;

    private Long wardId;        // ADD THIS (The one causing the error)
    private String wardName;

    private Long streetId;      // ADD THIS
    private String streetName;
}
