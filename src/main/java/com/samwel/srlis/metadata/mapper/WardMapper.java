package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.metadata.dto.WardDTO;
import com.samwel.srlis.metadata.entity.Ward;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig; // Import the config
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapStructConfig.class, uses = {CouncilMapper.class, StreetMapper.class}) // Using central config
public interface WardMapper {

    @Mapping(source = "council.councilId", target = "councilId")
    @Mapping(source = "council.name", target = "councilName")

    @Mapping(source = "council.district.name", target = "districtName")
    @Mapping(source = "council.district.districtId", target = "districtId")

    @Mapping(source = "council.district.region.name", target = "regionName")
    @Mapping(source = "council.district.region.regionId", target = "regionId")
    WardDTO toDto(Ward ward);

    @Mapping(source = "councilId", target = "council.councilId")
    Ward toEntity(WardDTO wardDTO);

    List<WardDTO> toDtoList(List<Ward> wards);
    List<Ward> toEntityList(List<WardDTO> wardDTOs);
}