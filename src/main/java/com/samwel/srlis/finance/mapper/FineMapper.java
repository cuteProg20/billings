package com.samwel.srlis.finance.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.finance.dto.FineDTO;
import com.samwel.srlis.finance.entity.Fine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface FineMapper {

    @Mapping(target = "userId", source = "user.userId")

    @Mapping(target = "issuedTo", expression = "java(fine.getUser().getFirstName() + \" \" + fine.getUser().getLastName())")
    FineDTO toDto(Fine fine);

    @Mapping(target = "user.userId", source = "userId")

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Fine toEntity(FineDTO dto);
}