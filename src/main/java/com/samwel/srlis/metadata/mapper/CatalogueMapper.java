package com.samwel.srlis.metadata.mapper;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.metadata.dto.CatalogueDTO;
import com.samwel.srlis.metadata.entity.Catalogue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface CatalogueMapper {

    //@Mapping(target = "serviceCount", expression = "java(catalogue.getServices() != null ? catalogue.getServices().size() : 0)")
    CatalogueDTO toDto(Catalogue catalogue);

    @Mapping(target = "services", ignore = true)

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)

    Catalogue toEntity(CatalogueDTO dto);
}
