package com.samwel.srlis.finance.mapper;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.ProjectFeeDTO;
import com.samwel.srlis.finance.entity.ProjectFee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface ProjectFeeMapper {
    @Mapping(target = "feeTypeId", source = "feeType.feeTypeId")
    ProjectFeeDTO toDto(ProjectFee projectFee);

    @Mapping(target = "feeType.feeTypeId", source = "feeTypeId")
    ProjectFee toEntity(ProjectFeeDTO dto);
}