package com.samwel.srlis.actor.dto.junction;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRoleDTO {
    private Long userId;
    private Long roleId;
    private String userName; // Derived from User entity
    private String roleName; // Derived from Role entity
    private LocalDateTime createdAt;
}