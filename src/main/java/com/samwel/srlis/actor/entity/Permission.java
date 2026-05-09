package com.samwel.srlis.actor.entity;

import com.samwel.srlis.actor.entity.junction.PermissionResource;
import com.samwel.srlis.actor.entity.junction.RolePermission;
import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "permission")
@EqualsAndHashCode(callSuper = true, exclude = {"rolePermissions"})
@ToString(callSuper = true, exclude = {"rolePermissions"})
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Permission extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permission_id")
    private Long permissionId;

    private String name;

    @Transient
    private List<String> roleNames;

    @OneToMany(mappedBy = "permission", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<RolePermission> rolePermissions = new HashSet<>();

    @OneToMany(mappedBy = "permission", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<PermissionResource> permissionResources = new HashSet<>();
}
