package com.samwel.srlis.actor.dto.junction;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RolePermissionDTO {
    private Long roleId;
    private Long permissionId;
    private LocalDateTime createdAt;

    private String roleName;
    private String permissionName;
}