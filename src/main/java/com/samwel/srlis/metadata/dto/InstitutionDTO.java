package com.samwel.srlis.metadata.dto;

import lombok.Data;
import java.util.List;

@Data
public class InstitutionDTO {
    private Long institutionId;
    private String name;
    private String tin;
    private String brela;
    private String businessLicense;
    private String status;
    private Long councilId;
    private String councilName;

    private Long districtId;
    private String districtName;

    private Long regionId;
    private String regionName;

    private String wardId;
    private String wardName;
    private String streetId;
    private String streetName;

    private List<OfficeDTO> offices; // Child collection
}
