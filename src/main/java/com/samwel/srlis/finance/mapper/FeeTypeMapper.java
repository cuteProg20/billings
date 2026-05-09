package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.FeeTypeDTO;
import com.samwel.srlis.finance.entity.FeeType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface FeeTypeMapper {

    // Mapping collections to derived counts
    @Mapping(target = "feeStructureCount", expression = "java(feeType.getFeeStructures() != null ? feeType.getFeeStructures().size() : 0)")
    @Mapping(target = "projectFeeCount", expression = "java(feeType.getProjectFees() != null ? feeType.getProjectFees().size() : 0)")
    FeeTypeDTO toDto(FeeType feeType);

    @Mapping(target = "feeStructures", ignore = true)
    @Mapping(target = "projectFees", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    FeeType toEntity(FeeTypeDTO dto);
}
