package com.samwel.srlis.workflow.mapper;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.ProcessDTO;
import com.samwel.srlis.workflow.entity.Process;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface ProcessMapper {

    // --- toDto (Updated Method) ---
    //@Mapping(target = "serviceCount", expression = "java(process.getServices() != null ? process.getServices().size() : 0)")
    @Mapping(target = "hasApprovalStages", expression = "java(process.getApprovalStages() != null)")
    // FIX: Add mapping for the count of linked Fee Structures
    //@Mapping(target = "feeStructureCount", expression = "java(process.getFeeStructures() != null ? process.getFeeStructures().size() : 0)")
    ProcessDTO toDto(Process process);

    // --- toEntity (Remains the same as it ignores collections) ---
    @Mapping(target = "services", ignore = true)
    @Mapping(target = "processDocuments", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    com.samwel.srlis.workflow.entity.Process toEntity(ProcessDTO dto);
}