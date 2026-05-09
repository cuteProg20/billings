package com.samwel.srlis.workflow.mapper;


import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.entity.ApprovalStage;
import com.samwel.srlis.workflow.dto.ApprovalStageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface ApprovalStageMapper {

    @Mapping(target = "processId", source = "process.processId")
    ApprovalStageDTO toDto(ApprovalStage approvalStage);

    @Mapping(target = "process", expression = "java(Process.builder().processId(dto.getProcessId()).build())")

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ApprovalStage toEntity(ApprovalStageDTO dto);

    List<ApprovalStageDTO> toDtoList(List<ApprovalStage> entities);
}
