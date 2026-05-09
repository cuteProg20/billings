package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.FeeStructureDTO;
import com.samwel.srlis.finance.entity.FeeStructure;
import com.samwel.srlis.finance.entity.FeeType;
import com.samwel.srlis.finance.entity.Offering;
import com.samwel.srlis.workflow.entity.Process;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import java.util.List;

@Mapper(config = MapStructConfig.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FeeStructureMapper {

    // --- toDto: Entity to DTO ---
    @Mapping(target = "feeTypeGfccode", source = "feeType.gfsCode")
    @Mapping(target = "feeTypeName", source = "feeType.name")
    @Mapping(target = "offeringId", source = "offering.offeringId")
    @Mapping(target = "offeringName", source = "offering.name")
    FeeStructureDTO toDto(FeeStructure feeStructure);

    List<FeeStructureDTO> toDtoList(List<FeeStructure> feeStructures);

    // --- toEntity: DTO to Entity ---
    @Mapping(target = "feeType.gfsCode", source = "feeTypeGfccode")
    @Mapping(target = "feeType", ignore = true)
    @Mapping(target = "services", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "offering", ignore = true)
    FeeStructure toEntity(FeeStructureDTO dto);

    // Optional: Update existing entity
    @Mapping(target = "feeType.gfsCode", source = "feeTypeGfccode")
    @Mapping(target = "feeType", ignore = true)
    @Mapping(target = "services", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "offering", ignore = true)
    void updateEntityFromDto(FeeStructureDTO dto, @MappingTarget FeeStructure entity);

    // --- Helper Methods ---
    default FeeType mapFeeTypeGfccodeToFeeType(String gfsCode) {
        return FeeType.builder().gfsCode(gfsCode).build();
    }

    default Offering mapOfferingIdToOffering(Long offeringId) {
        return offeringId != null ? Offering.builder().offeringId(offeringId).build() : null;
    }
}