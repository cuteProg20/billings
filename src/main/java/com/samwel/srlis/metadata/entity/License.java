package com.samwel.srlis.metadata.entity;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDateTime;

@Entity
@Table(name = "license")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class License extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "license_id")
    private Long licenseId;

    @Column(length = 50, nullable = false, name = "license_number")
    private String licenseNumber;

    @Column(length = 1000, nullable = true)
    private String revocationReason;

    @Column(name = "renewal_count")
    @Builder.Default
    private Integer renewalCount = 0;

    @Column(name = "board_approval_date")
    private LocalDateTime boardApprovalDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "surveyor_id", nullable = false)
    private Surveyor surveyor;

    // FK: SequenceID (1:1)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sequence_id", unique = true, nullable = false)
    private NumberSequence numberSequence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    // ALL ATTRIBUTES
    private LocalDateTime issueDate;
    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LicenseStatus status;

    public enum LicenseStatus {
        ACTIVE("Active"),
        EXPIRED("Expired");

        private final String displayName;
        LicenseStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
}
