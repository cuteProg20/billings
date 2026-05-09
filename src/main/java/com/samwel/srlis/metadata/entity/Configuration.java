package com.samwel.srlis.metadata.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "configuration")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Configuration extends AuditableEntity {
    // PK: Using name as natural primary key
    @Id
    @Column(name = "name")
    private String name;

    // ALL ATTRIBUTES
    private String value;
}