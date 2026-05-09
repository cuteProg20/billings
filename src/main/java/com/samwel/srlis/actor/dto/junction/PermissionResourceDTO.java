package com.samwel.srlis.actor.dto.junction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionResourceDTO {

    private Long permissionId;

    //private String permissionAction;

    private Long resourceId;
    private String resourceName;

}
