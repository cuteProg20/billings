package com.samwel.srlis.compliance.mapper;

import com.samwel.srlis.compliance.dto.AuditLogDto;
import com.samwel.srlis.compliance.entity.AuditLog;
import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface AuditLogMapper {

    /**
     * AuditLog#createdAt (AuditableEntity) → AuditLogDto#performedAt.
     * Filter fields (filterPerformedBy, filterAction, filterFrom, filterTo)
     * are ignored — they are bound directly from the form, not from the entity.
     */
    @Mapping(source = "createdAt", target = "performedAt")
    AuditLogDto toDto(AuditLog entity);

    List<AuditLogDto> toDtoList(List<AuditLog> entities);
}
