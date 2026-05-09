package com.samwel.srlis.actor.entity.junction;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;


@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResourceId implements Serializable {
    private Long permissionId;
    private Long resourceId;
}
