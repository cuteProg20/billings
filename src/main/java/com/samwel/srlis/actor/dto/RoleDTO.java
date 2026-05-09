package com.samwel.srlis.actor.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RoleDTO {
    private Long roleId;
    private String name;
    private String description;
    private LocalDateTime createdAt;


    private int permissionCount;

    private int serviceCount;
}