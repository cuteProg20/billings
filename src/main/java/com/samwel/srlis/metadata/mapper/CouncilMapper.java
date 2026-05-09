package com.samwel.srlis.metadata.mapper;


import com.samwel.srlis.metadata.dto.CouncilDTO;
import com.samwel.srlis.metadata.entity.Council;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {DistrictMapper.class, InstitutionMapper.class}) // Use parent and child mappers
public interface CouncilMapper {

    // Entity to DTO
    @Mapping(source = "district.districtId", target = "districtId")
    @Mapping(source = "district.name", target = "districtName")
    CouncilDTO toDto(Council entity);

    // DTO to Entity
    @Mapping(target = "district", ignore = true)
    Council toEntity(CouncilDTO dto);

    List<CouncilDTO> toDtoList(List<Council> entities);
}