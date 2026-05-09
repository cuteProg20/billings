package com.samwel.srlis.metadata.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.metadata.dto.FileTypeDTO;
import com.samwel.srlis.metadata.entity.FileType;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface FileTypeMapper {
    FileTypeDTO toDto(FileType fileType);
    FileType toEntity(FileTypeDTO dto);
}
