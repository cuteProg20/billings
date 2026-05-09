package com.samwel.srlis.finance.dto;

import com.samwel.srlis.finance.entity.Payment.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;



@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {

    private Long   paymentId;
    private String paymentReference;
    private String receiptNumber;

    @NotNull @Positive
    private BigDecimal    amountTZS;
    private BigDecimal    amountUSD;

    @Builder.Default
    private String        currency = "TZS";

    @NotNull
    private PaymentMethod paymentMethod;

    private String        transactionId;
    private LocalDateTime paidAt;
    private String        paidByName;
    private String        paidByPhone;
    private String        notes;
    private LocalDateTime createdAt;
    private String        createdBy;

    // Application link
    @NotNull
    private Long   applicationId;
    private String applicationNumber;

    // Invoice link
    @NotNull
    private Long   invoiceId;
    private String invoiceNumber;

    // ── Computed ──────────────────────────────────────────────────────────────

    public String getPaymentMethodDisplay() {
        return paymentMethod != null ? paymentMethod.getDisplayName() : "–";
    }
}