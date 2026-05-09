package com.samwel.srlis.metadata.mapper;

import com.fasterxml.jackson.databind.ser.std.StdKeySerializers;
import com.samwel.srlis.metadata.dto.OfficeDTO;
import com.samwel.srlis.metadata.entity.Office;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {InstitutionMapper.class}) // Only parent mapper needed
public interface OfficeMapper {

    // Entity to DTO
    @Mapping(source = "institution.institutionId", target = "institutionId")
    @Mapping(source = "institution.name", target = "institutionName")
    @Mapping(source = "institution.street.ward.council.councilId", target = "councilId")
    @Mapping(source = "institution.street.ward.council.name", target = "councilName")
    @Mapping(source = "institution.street.ward.council.district.districtId", target = "districtId")
    @Mapping(source = "institution.street.ward.council.district.name", target = "districtName")
    @Mapping(source = "institution.street.ward.council.district.region.regionId", target = "regionId")
    @Mapping(source = "institution.street.ward.council.district.region.name", target = "regionName")
    @Mapping(source = "institution.street.name", target = "streetName")
    @Mapping(source = "institution.street.streetId", target = "streetId")
    @Mapping(source = "institution.street.ward.name", target = "wardName")
    @Mapping(source = "institution.street.ward.wardId", target = "wardId")
    OfficeDTO toDto(Office entity);

    // DTO to Entity
    @Mapping(target = "institution", ignore = true)
    Office toEntity(OfficeDTO dto);

    List<OfficeDTO> toDtoList(List<Office> entities);
}