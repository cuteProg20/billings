package com.samwel.srlis.actor.entity.junction;

import com.samwel.srlis.actor.entity.Permission;
import com.samwel.srlis.actor.entity.Resource;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "permission_resource")
public class PermissionResource {
    @EmbeddedId
    private PermissionResourceId id;

    @ManyToOne(fetch = FetchType.LAZY) @MapsId("permissionId")
    private Permission permission;

    @ManyToOne(fetch = FetchType.LAZY) @MapsId("resourceId")
    private Resource resource;
}
