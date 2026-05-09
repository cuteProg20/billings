package com.samwel.srlis.actor.entity.junction;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.entity.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@Entity
@Table(name = "user_role")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter @Setter
@ToString(callSuper = true, exclude = {"user", "role"})
@EqualsAndHashCode(callSuper = true)
public class UserRole extends AuditableEntity {

    // Composite Primary Key definition
    @EmbeddedId
    private UserRoleId id;

    // Foreign Keys forming the composite key
    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
}