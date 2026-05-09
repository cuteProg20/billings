package com.samwel.srlis.metadata.mapper;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.metadata.dto.ConfigurationDTO;
import com.samwel.srlis.metadata.entity.Configuration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface ConfigurationMapper {
    ConfigurationDTO toDto(Configuration configuration);

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Configuration toEntity(ConfigurationDTO dto);
}
