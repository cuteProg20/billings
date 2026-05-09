package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.metadata.dto.InstitutionDTO;
import com.samwel.srlis.metadata.entity.Institution;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {CouncilMapper.class, OfficeMapper.class})
public interface InstitutionMapper {

    // Entity to DTO
    @Mapping(source = "street.ward.council.councilId", target = "councilId")
    @Mapping(source = "street.ward.council.name", target = "councilName")
    @Mapping(source = "street.ward.council.district.districtId", target = "districtId")
    @Mapping(source = "street.ward.council.district.name", target = "districtName")
    @Mapping(source = "street.ward.council.district.region.regionId", target = "regionId")
    @Mapping(source = "street.ward.council.district.region.name", target = "regionName")

    @Mapping(source = "street.ward.council.district.region.regionId", target = "wardId")
    @Mapping(source = "street.ward.council.district.region.name", target = "wardName")
    @Mapping(source = "street.ward.council.district.region.regionId", target = "streetId")
    @Mapping(source = "street.ward.council.district.region.name", target = "streetName")
    InstitutionDTO toDto(Institution entity);

    // DTO to Entity
    @Mapping(target = "offices", ignore = true)
    Institution toEntity(InstitutionDTO dto);

    List<InstitutionDTO> toDtoList(List<Institution> entities);
}