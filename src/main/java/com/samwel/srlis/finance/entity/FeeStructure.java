package com.samwel.srlis.finance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Process;
import com.samwel.srlis.workflow.entity.Service;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "fee_structure")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class FeeStructure extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fee_structure_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Long feeStructureId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fee_type_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private FeeType feeType;

    private BigDecimal amountTZS;
    private BigDecimal amountUSD;

    @OneToMany(mappedBy = "feeStructure", fetch = FetchType.EAGER)
    @Builder.Default
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<Service> services = new java.util.HashSet<>();


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offering_id", nullable = true)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Offering offering;
}