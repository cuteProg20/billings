package com.samwel.srlis.actor.entity;

import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.actor.entity.junction.UserRole;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.junction.ServiceRole;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.Set;

@Entity
@Table(name = "role")
@EqualsAndHashCode(callSuper = true, exclude = {"userRoles", "serviceRoles", "rolePermissions"})
@ToString(callSuper = true, exclude = {"serviceRoles", "rolePermissions"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
public class Role extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long roleId;

    private String name;
    private String description;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserRole> userRoles;

    @OneToMany(mappedBy = "role")
    private Set<ServiceRole> serviceRoles;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<RolePermission> rolePermissions;
}
