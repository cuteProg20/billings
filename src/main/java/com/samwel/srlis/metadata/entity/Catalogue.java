package com.samwel.srlis.metadata.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Service;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Entity
@Table(name = "catalogue")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"services"})
@ToString(callSuper = true, exclude = {"services"})
public class Catalogue extends AuditableEntity {
    @Id
    @Column(name = "code")
    private String code; // PK is Code (Natural Key)

    // ALL ATTRIBUTES
    private String name;
    private String description;
    private String status;

    // Relationship: The 'One' side for 1:M to SERVICE
    @OneToMany(mappedBy = "catalogue")
    private Set<Service> services;
}
