package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.metadata.dto.NumberSequenceDTO;
import com.samwel.srlis.metadata.entity.NumberSequence;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface NumberSequenceMapper {

    NumberSequenceMapper INSTANCE = Mappers.getMapper(NumberSequenceMapper.class);

    @Mapping(target = "sequenceType", source = "sequenceType")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "license", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    NumberSequence toEntity(NumberSequenceDTO dto);

    @Mapping(target = "sequenceType", source = "sequenceType")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "licenseId", source = "license.licenseId") // Assuming License has licenseId
    NumberSequenceDTO toDto(NumberSequence entity);
}