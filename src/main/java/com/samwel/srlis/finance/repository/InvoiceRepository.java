// package com.samwel.srlis.finance.repository
package com.samwel.srlis.finance.repository;

import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.finance.entity.Invoice.InvoiceStatus;
import com.samwel.srlis.workflow.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByApplication_ApplicationId(Long applicationId);
    List<Invoice> findByStatus(InvoiceStatus status);
    Optional<Invoice> findTopByApplication_ApplicationIdOrderByCreatedAtDesc(Long applicationId);
    boolean existsByApplication_ApplicationId(Long applicationId);
    @Query(value = "SELECT nextval('invoice_number_seq')", nativeQuery = true)
    Long nextInvoiceSequence();
    // Find by unique invoice number
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    // Find all invoices for a specific application
    List<Invoice> findByApplicationApplicationIdOrderByCreatedAtDesc(Long applicationId);
    // Find invoices by status
    List<Invoice> findByStatusOrderByCreatedAtDesc(InvoiceStatus status);
    // Find overdue invoices (dueDate < now and status not PAID/CANCELLED/WAIVED)
    @Query("SELECT i FROM Invoice i WHERE i.dueDate < :now " +
            "AND i.status NOT IN ('PAID', 'CANCELLED', 'WAIVED')")
    List<Invoice> findOverdueInvoices(@Param("now") LocalDateTime now);
    // Count invoices issued in current year (for sequential numbering)
    long countByInvoiceNumberStartingWith(String prefix); // e.g., "INV-2026"
    // Find latest invoice for an application (useful for checking if already invoiced)
    Optional<Invoice> findTopByApplicationOrderByCreatedAtDesc(Application application);
    // Search by application number or invoice number
    @Query("SELECT i FROM Invoice i WHERE i.invoiceNumber LIKE %:search% " +
            "OR i.application.applicationNumber LIKE %:search%")
    List<Invoice> searchByInvoiceOrApplicationNumber(@Param("search") String search);
    // Dashboard stats: unpaid invoices
    List<Invoice> findByStatusInOrderByDueDateAsc(List<InvoiceStatus> statuses);
    /**
     * Find the invoice for a given application ID.
     * Since there's usually only one invoice per application,
     * this returns Optional<Invoice> (most common pattern).
     */
    List<Invoice> findByApplicationApplicationId(Long applicationId);
    /**
     * Alternative: if you want all invoices (rare case),
     * or want to support multiple invoices in future
     */
    @Query("SELECT i FROM Invoice i WHERE i.application.applicationId = :applicationId")
    List<Invoice> findAllByApplicationId(@Param("applicationId") Long applicationId);
    // Optional: with fetch join for eager loading of payments if needed
    @Query("SELECT i FROM Invoice i LEFT JOIN FETCH i.payments WHERE i.application.applicationId = :applicationId")
    List<Invoice> findByApplicationIdWithPayments(@Param("applicationId") Long applicationId);

}