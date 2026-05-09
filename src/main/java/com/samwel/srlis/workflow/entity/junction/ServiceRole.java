package com.samwel.srlis.workflow.entity.junction;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Service;
import com.samwel.srlis.actor.entity.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "service_role")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ServiceRole extends AuditableEntity {

    // Composite Primary Key definition
    @EmbeddedId
    private com.samwel.srlis.workflow.entity.junction.ServiceRoleId id;

    // Foreign Keys forming the composite key
    @MapsId("serviceId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service; // FK to SERVICE

    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role; // FK to ROLE

    // No other attributes needed for a pure junction table
}