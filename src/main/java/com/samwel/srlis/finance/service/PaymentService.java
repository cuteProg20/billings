// package com.samwel.srlis.finance.service
package com.samwel.srlis.finance.service;

import com.samwel.srlis.finance.dto.PaymentDTO;
import com.samwel.srlis.finance.entity.Payment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PaymentService {

    PaymentDTO recordPayment(PaymentDTO paymentDTO);

    List<PaymentDTO> getPaymentsByApplication(Long applicationId);

    PaymentDTO getPaymentByReference(String paymentReference);

    PaymentDTO findByPaymentId(Long paymentId);

    List<PaymentDTO> getAllPayments();

    /**
     * Handle GePG callback — fully idempotent on paymentReference.
     */
    PaymentDTO handleGepgCallback(String billId, String paymentRef,
                                  String amountPaid, String currency);

    /** Attach a payment proof (slip / screenshot) to an invoice. */
    PaymentDTO attachProof(Long paymentId, MultipartFile file);

    PaymentDTO findById(Long paymentId);

    List<PaymentDTO> findByInvoice(Long invoiceId);

    List<PaymentDTO> findByApplication(Long applicationId);
}