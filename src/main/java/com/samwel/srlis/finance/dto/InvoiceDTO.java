package com.samwel.srlis.finance.dto;

import com.samwel.srlis.finance.entity.Invoice.InvoiceStatus;
import com.samwel.srlis.workflow.dto.AttachmentDTO;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDTO {

    private Long          invoiceId;
    private String        invoiceNumber;
    private String        createdByName;

    @NotNull @Positive
    private BigDecimal    amountTZS;
    private BigDecimal    amountUSD;

    private LocalDateTime dueDate;
    private LocalDateTime createdAt;

    @Builder.Default
    private InvoiceStatus status = InvoiceStatus.ISSUED;

    private BigDecimal    exchangeRateUsed;
    private String        waiverReason;

    // Service / process context
    private String serviceName;
    private String processName;
    private String createdBy;

    // Application link
    @NotNull
    private Long   applicationId;
    private String applicationNumber;

    // Children
    @Builder.Default
    private List<PaymentDTO>    payments      = new ArrayList<>();
    @Builder.Default
    private List<AttachmentDTO> paymentProofs = new ArrayList<>();

    // ── Computed ──────────────────────────────────────────────────────────────

    public BigDecimal getTotalPaid() {
        return payments.stream()
                .map(PaymentDTO::getAmountTZS)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getBalance() {
        return amountTZS == null ? BigDecimal.ZERO : amountTZS.subtract(getTotalPaid());
    }

    public boolean isSettled() {
        return status == InvoiceStatus.PAID || status == InvoiceStatus.WAIVED;
    }
}