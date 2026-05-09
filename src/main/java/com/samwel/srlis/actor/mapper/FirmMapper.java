package com.samwel.srlis.actor.mapper;

import com.samwel.srlis.actor.dto.FirmDTO;
import com.samwel.srlis.actor.entity.Firm;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;


@Mapper(config = MapStructConfig.class)
public interface FirmMapper {

    @Mapping(source = "street.streetId", target = "streetId")
    @Mapping(source = "street.name", target = "streetName")
    @Mapping(source = "street.ward.wardId", target = "wardId")
    @Mapping(source = "street.ward.name", target = "wardName")
    @Mapping(source = "street.ward.council.councilId", target = "councilId")
    @Mapping(source = "street.ward.council.name", target = "councilName")
    @Mapping(source = "street.ward.council.district.districtId", target = "districtId")
    @Mapping(source = "street.ward.council.district.name", target = "districtName")
    @Mapping(source = "street.ward.council.district.region.regionId", target = "regionId")
    @Mapping(source = "street.ward.council.district.region.name", target = "regionName")
    FirmDTO toDto(Firm firm);

    @Mapping(source = "streetId", target = "street.streetId")
    @Mapping(source = "streetName", target = "street.name")
    Firm toEntity(FirmDTO firmDTO);

    List<FirmDTO> toDtoList(List<Firm> firms);
    List<Firm> toEntityList(List<FirmDTO> firmDTOs);
}