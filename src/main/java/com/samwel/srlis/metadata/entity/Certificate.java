package com.samwel.srlis.metadata.entity;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDateTime;

@Entity
@Table(name = "certificate")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true, exclude = {"application", "surveyor"})   // ← important for recursion safety
public class Certificate extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "certificate_id")
    private Long certificateId;

    @Column(length = 50, nullable = false,  name = "certificate_number")
    private String certificateNumber;

    // FK: User (the beneficiary/owner of the certificate)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "surveyor_id", nullable = false)
    private Surveyor surveyor;

    // FK: NumberSequence (for generating certificate number, e.g. CERT-2026-000123)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sequence_id", unique = true, nullable = false)
    private NumberSequence numberSequence;

    // FK: Application (1:1 – one application → one certificate)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id",  nullable = false)
    private Application application;

    // Core attributes
    private LocalDateTime issueDate;
    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CertificateStatus status;

    public enum CertificateStatus {
        ACTIVE("Active"),
        EXPIRED("Expired"),
        REVOKED("Revoked"),
        SUSPENDED("Suspended");

        private final String displayName;

        CertificateStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Helper methods (optional but very useful)
    public boolean isActive() {
        return status == CertificateStatus.ACTIVE &&
                (expiryDate == null || expiryDate.isAfter(LocalDateTime.now()));
    }

    public boolean isExpired() {
        return status == CertificateStatus.EXPIRED ||
                (expiryDate != null && expiryDate.isBefore(LocalDateTime.now()));
    }
}
