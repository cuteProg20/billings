// package com.samwel.srlis.finance.repository
package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByApplicationApplicationIdOrderByPaidAtDesc(Long applicationId);
    List<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByPaymentReference(String paymentReference);
    boolean existsByPaymentReference(String paymentReference);
    List<Payment> findByInvoice_InvoiceId(Long invoiceId);
    List<Payment> findByApplication_ApplicationId(Long applicationId);
    @Query("""
        SELECT COALESCE(SUM(p.amountTZS), 0)
        FROM Payment p
        WHERE p.invoice.invoiceId = :invoiceId
        """)
    BigDecimal sumPaidByInvoice(@Param("invoiceId") Long invoiceId);

    @Query(value = "SELECT nextval('payment_reference_seq')", nativeQuery = true)
    Long nextPaymentSequence();
}