package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.OfferingDTO;
import com.samwel.srlis.finance.entity.Offering;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import java.util.List;

@Mapper(config = MapStructConfig.class, unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {FeeStructureMapper.class})
public interface OfferingMapper {

    // --- toDto: Entity to DTO ---

    // Maps the 1:M collection using the FeeStructureMapper dependency
    @Mapping(target = "feeStructures", source = "feeStructures")
    OfferingDTO toDto(Offering offering);

    List<OfferingDTO> toDtoList(List<Offering> offerings);

    // --- toEntity: DTO to Entity ---

    // FIX: IGNORE the collection target field to prevent Builder errors.
    @Mapping(target = "feeStructures", ignore = true)

    // Ignore audit fields
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Offering toEntity(OfferingDTO dto);
}