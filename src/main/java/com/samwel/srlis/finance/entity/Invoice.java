package com.samwel.srlis.finance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "invoice")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"payments", "paymentProofs", "application"})
@ToString(callSuper = true, exclude = {"payments", "paymentProofs", "application"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Invoice extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Long invoiceId;

    @Column(name = "invoice_number", unique = true, nullable = false)
    private String invoiceNumber;

    @Column(name = "created_by_name")
    private String createdByName;

    @Column(name = "amount_tzs", precision = 15, scale = 2, nullable = false)
    private BigDecimal amountTZS;

    @Column(name = "amount_usd", precision = 15, scale = 2)
    private BigDecimal amountUSD;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private InvoiceStatus status = InvoiceStatus.ISSUED;

    @Column(name = "exchange_rate_used", precision = 10, scale = 4)
    private BigDecimal exchangeRateUsed;

    @Column(name = "waiver_reason", columnDefinition = "TEXT")
    private String waiverReason;

    // ── Relationships ─────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Payment> payments = new HashSet<>();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Attachment> paymentProofs = new HashSet<>();

    // ── Helper Methods (CRITICAL) ─────────────────────────────────────────

    public void addPayment(Payment payment) {
        if (payment == null) return;
        payments.add(payment);
        payment.setInvoice(this);
        recalculateStatus();
    }

    public void removePayment(Payment payment) {
        if (payment == null) return;
        payments.remove(payment);
        payment.setInvoice(null);
        recalculateStatus();
    }

    public void addPaymentProof(Attachment proof) {
        if (proof == null) return;
        paymentProofs.add(proof);
        proof.setInvoice(this);
    }

    // ── Financial Logic (VERY IMPORTANT) ──────────────────────────────────

    @Transient
    public BigDecimal getTotalPaidTZS() {
        return payments.stream()
                .map(p -> p.getAmountTZS() != null ? p.getAmountTZS() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transient
    public BigDecimal getBalanceTZS() {
        return amountTZS.subtract(getTotalPaidTZS());
    }

    public void recalculateStatus() {
        BigDecimal paid = getTotalPaidTZS();

        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            status = InvoiceStatus.ISSUED;
        } else if (paid.compareTo(amountTZS) < 0) {
            status = InvoiceStatus.PARTIALLY_PAID;
        } else {
            status = InvoiceStatus.PAID;
        }
    }

    // ── Validation ────────────────────────────────────────────────────────

    @PrePersist
    @PreUpdate
    public void validateAmounts() {
        if (amountTZS == null || amountTZS.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Invoice amount must be non-null and non-negative");
        }
    }

    // ── Enum ──────────────────────────────────────────────────────────────

    public enum InvoiceStatus {
        ISSUED("Issued"),
        PARTIALLY_PAID("Partially Paid"),
        PAID("Paid"),
        OVERDUE("Overdue"),
        CANCELLED("Cancelled"),
        WAIVED("Waived");

        private final String displayName;
        InvoiceStatus(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
}
