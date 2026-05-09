package com.samwel.srlis.actor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FirmDTO {

    private Long firmId;

    // Firm fields
    private String firmName;
    private String tin;
    private String businessLicense;
    private String brela;
    private String phone;
    private String email;

    private String plotNumber;
    private String postalAddress;

    // Foreign Key mapping
    private Long streetId;
    private String streetName;

    
    private Long wardId;
    private String wardName;

    private Long councilId;
    private String councilName;

    private Long districtId;
    private String districtName;

    private Long regionId;
    private String regionName;

}