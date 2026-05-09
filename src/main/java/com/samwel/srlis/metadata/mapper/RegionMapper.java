// RegionMapper.java

package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.metadata.dto.RegionDTO;
import com.samwel.srlis.metadata.entity.Region;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

// Assume all child mappers (DistrictMapper, CouncilMapper, InstitutionMapper, OfficeMapper) are defined
@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {DistrictMapper.class}) // Region only needs DistrictMapper to handle its children
public interface RegionMapper {

    RegionDTO toDto(Region entity);

    // For DTO to Entity, ignore the collection to prevent Hibernate issues
    @Mapping(target = "districts", ignore = true)
    Region toEntity(RegionDTO dto);

    List<RegionDTO> toDtoList(List<Region> entities);
}