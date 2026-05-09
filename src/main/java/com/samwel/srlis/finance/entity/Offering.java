package com.samwel.srlis.finance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "offering")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter // Ensure class-level getter is present
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"feeStructures"})
@ToString(callSuper = true, exclude = {"feeStructures"})
public class Offering extends AuditableEntity {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long offeringId;

    @Column(unique = true)
    private String name;

    private String description;

    @OneToMany(mappedBy = "offering", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @Getter
    private Set<FeeStructure> feeStructures = new HashSet<>();
}