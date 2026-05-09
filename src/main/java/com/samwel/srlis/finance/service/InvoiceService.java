package com.samwel.srlis.finance.service;


import com.samwel.srlis.finance.dto.InvoiceDTO;
import java.util.List;


public interface InvoiceService {

    InvoiceDTO generateForApplication(Long applicationId);

    InvoiceDTO findById(Long invoiceId);

    InvoiceDTO findLatestForApplication(Long applicationId);

    List<InvoiceDTO> findAllForApplication(Long applicationId);

    /**
     * Recompute balance from all payments; flip status between
     * ISSUED → PARTIALLY_PAID → PAID; propagate PaymentStatus to Application.
     */
    InvoiceDTO reconcile(Long invoiceId);

    /** Staff: cancel an unpaid invoice. */
    InvoiceDTO cancel(Long invoiceId);

    /** Senior staff: waive an invoice and mark application as WAIVED. */
    InvoiceDTO waive(Long invoiceId, String reason);
}

