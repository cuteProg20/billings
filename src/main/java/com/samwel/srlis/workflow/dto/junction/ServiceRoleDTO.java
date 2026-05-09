package com.samwel.srlis.workflow.dto.junction;


import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceRoleDTO {
    private Long serviceId;
    private Long roleId;
    private LocalDateTime createdAt;

    private String serviceName;
    private String roleName;
}
