package com.samwel.srlis.workflow.dto;

import com.samwel.srlis.metadata.dto.StreetDTO;
import com.samwel.srlis.metadata.entity.Street;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Project entity – used for both creation, update and response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProjectDTO {

    private Long projectId;

    private String name;

    private String scheme;               // e.g. "DETAILED_PLANNING_SCHEME"

    private String schemeNumber;

    private BigDecimal value;

    private String supervisorName;

    private String supervisorPhone;

    private Long streetId;
    private String streetName;

    private Long regionId;
    private String regionName;

    private Long wardId;
    private String wardName;

    private Long councilId;
    private String councilName;

    private Long districtId;
    private String districtName;


    // File-related fields (display/download only – not for upload)
    private String contractFilePath;
    private String contractFileName;
    private String affidavitFilePath;
    private String affidavitFileName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String lastModifiedBy;
    private LocalDateTime deletedAt;
    private boolean deleted;

    private Long applicationId;
    private boolean highValue;
}