package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.metadata.dto.DistrictDTO;
import com.samwel.srlis.metadata.dto.RegionDTO; // Assuming RegionDTO is available
import com.samwel.srlis.metadata.entity.District;
import com.samwel.srlis.metadata.entity.Region;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {RegionMapper.class, CouncilMapper.class}) // Use parent and child mappers
public interface DistrictMapper {

    // Entity to DTO (Extract parent ID and map children)
    @Mapping(source = "region.regionId", target = "regionId")
    @Mapping(source = "region.name", target = "regionName")
    @Mapping(source = "councils", target = "councils")
    DistrictDTO toDto(District entity);

    // DTO to Entity (Ignore collections and parent reference for safe update)
    @Mapping(target = "region", ignore = true)
    @Mapping(target = "councils", ignore = true)
    District toEntity(DistrictDTO dto);

    List<DistrictDTO> toDtoList(List<District> entities);
}