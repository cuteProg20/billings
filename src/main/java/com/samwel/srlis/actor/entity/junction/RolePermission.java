package com.samwel.srlis.actor.entity.junction;

import com.samwel.srlis.actor.entity.Permission;
import com.samwel.srlis.actor.entity.Role;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "role_permission")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RolePermission extends AuditableEntity {

    // Composite Primary Key definition
    @EmbeddedId
    private RolePermissionId id;

    // Foreign Keys forming the composite key
    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @MapsId("permissionId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", nullable = false)
    private Permission permission;
}
