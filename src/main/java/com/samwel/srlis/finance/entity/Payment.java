package com.samwel.srlis.finance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import com.samwel.srlis.workflow.entity.Application;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"application", "invoice"})
@ToString(callSuper = true, exclude = {"application", "invoice"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Payment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "payment_reference", unique = true, nullable = false)
    private String paymentReference;

    @Column(name = "amount_tzs", precision = 15, scale = 2)
    private BigDecimal amountTZS;

    @Column(name = "amount_usd", precision = 15, scale = 2)
    private BigDecimal amountUSD;

    @Column(name = "currency", length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "receipt_number")
    private String receiptNumber;

    @Column(name = "paid_by_name")
    private String paidByName;

    @Column(name = "paid_by_phone")
    private String paidByPhone;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    public enum PaymentMethod {
        CASH("Cash"),
        BANK_TRANSFER("Bank Transfer"),
        MOBILE_MONEY("Mobile Money"),
        CREDIT_CARD("Credit / Debit Card"),
        GEPG("Government Electronic Payment Gateway (GePG)"),
        CHEQUE("Cheque");

        private final String displayName;
        PaymentMethod(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
}