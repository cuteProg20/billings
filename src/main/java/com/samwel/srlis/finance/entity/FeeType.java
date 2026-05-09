package com.samwel.srlis.finance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "fee_type")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"feeStructures", "projectFees"})
@ToString(callSuper = true, exclude = {"feeStructures", "projectFees"})
public class FeeType extends AuditableEntity {

    @Id
    @Column(name = "fee_type_id")
    private Long feeTypeId;

    @Column(nullable = false, length = 50, unique = false)
    private String gfsCode;

    private String name;
    // Relationship: The 'One' side for 1:M
    @OneToMany(mappedBy = "feeType", fetch = FetchType.EAGER)
    @Builder.Default
    private Set<FeeStructure> feeStructures = new HashSet<>();

    @OneToMany(mappedBy = "feeType")
    @Builder.Default
    private Set<ProjectFee> projectFees = new HashSet<>();;
}
