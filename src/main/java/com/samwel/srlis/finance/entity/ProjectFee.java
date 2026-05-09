package com.samwel.srlis.finance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "project_fee")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ProjectFee extends AuditableEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_fee_id")
    private Long projectFeeId;

    // FK: FeeTypeID
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_type_id", nullable = false)
    private FeeType feeType;

    // ALL ATTRIBUTES
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Double rate;

    @Enumerated(EnumType.STRING)  // Important!
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.ACTIVE;


    public enum Status {
        ACTIVE,
        INACTIVE
    }
}
