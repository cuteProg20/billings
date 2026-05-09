package com.samwel.srlis.actor.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PermissionDTO {
    private Long permissionId;
    private String name;
    private String description;
    private List<String> roleNames;
    private int roleCount;
}
