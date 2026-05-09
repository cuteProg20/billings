package com.samwel.srlis.finance.service.impl;

import com.samwel.srlis.finance.dto.InvoiceDTO;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.finance.mapper.InvoiceMapper;
import com.samwel.srlis.finance.repository.InvoiceRepository;
import com.samwel.srlis.finance.repository.PaymentRepository;
import com.samwel.srlis.finance.service.InvoiceService;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;
    private final PaymentRepository paymentRepository;
    private final ApplicationRepository applicationRepository;

    private static final BigDecimal DEFAULT_RATE_TZS_PER_USD = new BigDecimal("2500.00");

    @Override
    public InvoiceDTO generateForApplication(Long applicationId) {
        Application app = findApplicationOrThrow(applicationId);

        // Idempotent — return existing if already issued
        return invoiceRepository
                .findTopByApplication_ApplicationIdOrderByCreatedAtDesc(applicationId)
                .map(invoiceMapper::toDTO)
                .orElseGet(() -> {
                    BigDecimal amountTZS = resolveServiceFee(app);
                    BigDecimal amountUSD = amountTZS.divide(
                            DEFAULT_RATE_TZS_PER_USD, 2, RoundingMode.HALF_UP);

                    Invoice invoice = Invoice.builder()
                            .invoiceNumber(generateInvoiceNumber())
                            .application(app)
                            .amountTZS(amountTZS)
                            .amountUSD(amountUSD)
                            .exchangeRateUsed(DEFAULT_RATE_TZS_PER_USD)
                            .status(Invoice.InvoiceStatus.ISSUED)
                            .dueDate(LocalDateTime.now().plusDays(30))
                            .createdByName("SYSTEM")
                            .build();

                    Invoice saved = invoiceRepository.save(invoice);
                    log.info("Invoice {} generated for application {}",
                            saved.getInvoiceNumber(), app.getApplicationNumber());
                    return invoiceMapper.toDTO(saved);
                });
    }

    // ── RECONCILE ─────────────────────────────────────────────────────────────

    @Override
    public InvoiceDTO reconcile(Long invoiceId) {
        Invoice invoice = findInvoiceOrThrow(invoiceId);
        BigDecimal paid    = paymentRepository.sumPaidByInvoice(invoiceId);
        BigDecimal balance = invoice.getAmountTZS().subtract(paid);

        Invoice.InvoiceStatus newStatus;
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            newStatus = Invoice.InvoiceStatus.PAID;
        } else if (paid.compareTo(BigDecimal.ZERO) > 0) {
            newStatus = Invoice.InvoiceStatus.PARTIALLY_PAID;
        } else {
            newStatus = Invoice.InvoiceStatus.ISSUED;
        }

        invoice.setStatus(newStatus);
        Invoice saved = invoiceRepository.save(invoice);

        // Propagate to application
        Application app = saved.getApplication();
        Application.PaymentStatus appPaymentStatus = switch (newStatus) {
            case PAID            -> Application.PaymentStatus.PAID;
            case PARTIALLY_PAID  -> Application.PaymentStatus.PARTIALLY_PAID;
            default              -> Application.PaymentStatus.PENDING;
        };
        app.setPaymentStatus(appPaymentStatus);
        applicationRepository.save(app);

        log.info("Invoice {} reconciled → {} | app payment status → {}",
                saved.getInvoiceNumber(), newStatus, appPaymentStatus);
        return invoiceMapper.toDTO(saved);
    }

    // ── READS ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public InvoiceDTO findById(Long invoiceId) {
        return invoiceMapper.toDTO(findInvoiceOrThrow(invoiceId));
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDTO findLatestForApplication(Long applicationId) {
        return invoiceRepository
                .findTopByApplication_ApplicationIdOrderByCreatedAtDesc(applicationId)
                .map(invoiceMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No invoice found for application: " + applicationId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDTO> findAllForApplication(Long applicationId) {
        return invoiceRepository.findByApplication_ApplicationId(applicationId)
                .stream().map(invoiceMapper::toDTO).toList();
    }

    // ── CANCEL / WAIVE ────────────────────────────────────────────────────────

    @Override
    public InvoiceDTO cancel(Long invoiceId) {
        Invoice invoice = findInvoiceOrThrow(invoiceId);
        if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot cancel a paid invoice.");
        }
        invoice.setStatus(Invoice.InvoiceStatus.CANCELLED);
        return invoiceMapper.toDTO(invoiceRepository.save(invoice));
    }

    @Override
    public InvoiceDTO waive(Long invoiceId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Waiver reason is required.");
        }
        Invoice invoice = findInvoiceOrThrow(invoiceId);
        invoice.setStatus(Invoice.InvoiceStatus.WAIVED);
        invoice.setWaiverReason(reason);

        Application app = invoice.getApplication();
        app.setPaymentStatus(Application.PaymentStatus.WAIVED);
        applicationRepository.save(app);

        return invoiceMapper.toDTO(invoiceRepository.save(invoice));
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private Invoice findInvoiceOrThrow(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + id));
    }

    private Application findApplicationOrThrow(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
    }

    private BigDecimal resolveServiceFee(Application app) {
        BigDecimal fee = app.getTotalAmountTZS();
        return (fee != null && fee.compareTo(BigDecimal.ZERO) > 0)
                ? fee : new BigDecimal("50000.00");  // fallback fee
    }

    private String generateInvoiceNumber() {
        Long seq = invoiceRepository.nextInvoiceSequence();
        return "INV-%d-%06d".formatted(Year.now().getValue(), seq);
    }
    /**
     * Finds the invoice associated with the given application ID.
     * Returns Optional.empty() if no invoice exists.
     */
    public List<InvoiceDTO> getInvoiceByApplicationId(Long applicationId) {
        if (applicationId == null) {
            log.warn("Attempted to fetch invoices with null application ID");
            return Collections.emptyList();
        }

        log.debug("Fetching invoices for application ID: {}", applicationId);

        List<Invoice> invoices = invoiceRepository.findByApplicationApplicationId(applicationId);

        if (invoices.isEmpty()) {
            log.info("No invoices found for application ID: {}", applicationId);
            return Collections.emptyList();
        }

        List<InvoiceDTO> dtos = invoiceMapper.toDTOList(invoices);
        log.info("Found {} invoice(s) for application ID {}: {}",
                dtos.size(), applicationId, dtos.stream().map(InvoiceDTO::getInvoiceId).toList());

        return dtos;
    }

    /**
     * Returns all invoices with payments eagerly fetched for the given application ID.
     * Returns empty list if none found or input is invalid.
     */
    public List<InvoiceDTO> getInvoiceWithPaymentsByApplicationId(Long applicationId) {
        if (applicationId == null) {
            log.warn("Attempted to fetch invoices with payments using null application ID");
            return Collections.emptyList();
        }

        log.debug("Fetching invoices with payments for application ID: {}", applicationId);

        // Assuming your repository has a method that fetches invoices with payments
        // (e.g. using @EntityGraph or JOIN FETCH)
        List<Invoice> invoices = invoiceRepository.findAllByApplicationId(applicationId);  // or use a fetch method

        if (invoices.isEmpty()) {
            log.info("No invoices (with payments) found for application ID: {}", applicationId);
            return Collections.emptyList();
        }

        // Optional: log payment counts for visibility
        invoices.forEach(inv -> {
            int paymentCount = inv.getPayments() != null ? inv.getPayments().size() : 0;
            log.debug("Invoice {} has {} payment(s)", inv.getInvoiceId(), paymentCount);
        });

        List<InvoiceDTO> dtos = invoiceMapper.toDTOList(invoices);
        log.info("Found {} invoice(s) with payments for application ID {}: {}",
                dtos.size(), applicationId, dtos.stream().map(InvoiceDTO::getInvoiceId).toList());

        return dtos;
    }
}
