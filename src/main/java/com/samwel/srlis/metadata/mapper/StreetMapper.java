package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.metadata.dto.StreetDTO;
import com.samwel.srlis.metadata.entity.Street;
import com.samwel.srlis.actor.entity.Firm;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig; // Import the config
import org.mapstruct.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = MapStructConfig.class, uses = {WardMapper.class}) // Using central config
public interface StreetMapper {

    // The Street entity PK is councilId, which maps to StreetDTO's councilId field (assuming councilId is the street PK)
    @Mapping(source = "ward.wardId", target = "wardId")
    @Mapping(source = "ward.name", target = "wardName")
    @Mapping(source = "ward.council.councilId", target = "councilId")
    @Mapping(source = "ward.council.name", target = "councilName")
    @Mapping(source = "ward.council.district.name", target = "districtName")
    @Mapping(source = "ward.council.district.districtId", target = "districtId")
    @Mapping(source = "ward.council.district.region.regionId", target = "regionId")
    @Mapping(source = "ward.council.district.region.name", target = "regionName")
    StreetDTO toDto(Street street);


    @Mapping(target = "firms", ignore = true)
    Street toEntity(StreetDTO streetDTO);

    List<StreetDTO> toDtoList(List<Street> streets);
    List<Street> toEntityList(List<StreetDTO> streetDTOs);

    default Set<Long> mapFirmsToIds(Set<Firm> firms) {
        if (firms == null) {
            return null;
        }
        return firms.stream()
                .map(Firm::getFirmId)
                .collect(Collectors.toSet());
    }
}