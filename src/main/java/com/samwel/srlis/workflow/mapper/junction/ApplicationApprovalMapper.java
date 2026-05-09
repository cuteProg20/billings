package com.samwel.srlis.workflow.mapper.junction;

import com.samwel.srlis.core.config.actuator.config.MapStructConfig;
import com.samwel.srlis.workflow.dto.junction.ApplicationApprovalDTO;
import com.samwel.srlis.workflow.entity.junction.ApplicationApproval;
import com.samwel.srlis.actor.mapper.UserMapper;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapStructConfig.class, uses = {UserMapper.class})
public interface ApplicationApprovalMapper {

    @Mapping(source = "application.applicationId", target = "applicationId")
    @Mapping(source = "application.applicationNumber", target = "applicationNumber")
    @Mapping(source = "approvalStage.approvalStageId", target = "approvalStageId")
    //@Mapping(source = "approvalStage.stage", target = "stageName")
    @Mapping(source = "approver.userId", target = "approverUserId")
    @Mapping(target = "approverFullName", expression = "java(getFullName(applicationApproval.getApprover()))")
    @Mapping(source = "action", target = "actionDisplayName", qualifiedByName = "actionToDisplayName")
    ApplicationApprovalDTO toDto(ApplicationApproval applicationApproval);

    @Named("actionToDisplayName")
    default String actionToDisplayName(ApplicationApproval.ApprovalAction action) {
        return action != null ? action.getDisplayName() : null;
    }

    default String getFullName(com.samwel.srlis.actor.entity.User user) {
        if (user == null) return null;
        return user.getFirstName() + " " + user.getLastName();
    }

    ApplicationApproval toEntity(ApplicationApprovalDTO applicationApproval);

    // Optional: list mapping
    default List<ApplicationApprovalDTO> toDtoList(List<ApplicationApproval> approvals) {
        return approvals.stream()
                .map(this::toDto)
                .toList();
    }
}
