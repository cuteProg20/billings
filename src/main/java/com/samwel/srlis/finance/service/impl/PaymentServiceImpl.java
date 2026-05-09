// package com.samwel.srlis.finance.service.impl
package com.samwel.srlis.finance.service.impl;

import com.samwel.srlis.finance.dto.PaymentDTO;
import com.samwel.srlis.finance.entity.Invoice;
import com.samwel.srlis.finance.entity.Payment;
import com.samwel.srlis.finance.mapper.PaymentMapper;
import com.samwel.srlis.finance.repository.InvoiceRepository;
import com.samwel.srlis.finance.repository.PaymentRepository;
import com.samwel.srlis.finance.service.InvoiceService;
import com.samwel.srlis.finance.service.PaymentService;
import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import com.samwel.srlis.workflow.repository.ApplicationRepository;
import com.samwel.srlis.workflow.repository.AttachmentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaymentServiceImpl implements PaymentService {


    private final PaymentRepository paymentRepository;
    private final ApplicationRepository applicationRepository;
    private final PaymentMapper paymentMapper;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    private final AttachmentRepository attachmentRepository;

    //@Value("${app.storage.payment-proofs:uploads/payment-proofs}")
    private String proofStoragePath;

    // ── RECORD MANUAL PAYMENT ─────────────────────────────────────────────────

    @Override
    public PaymentDTO recordPayment(PaymentDTO dto) {
        Invoice invoice = invoiceRepository.findById(dto.getInvoiceId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice not found: " + dto.getInvoiceId()));

        Application app = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Application not found: " + dto.getApplicationId()));

        String ref = generatePaymentReference();

        Payment payment = Payment.builder()
                .paymentReference(ref)
                .receiptNumber(ref.replace("PAY", "RCP"))
                .amountTZS(dto.getAmountTZS())
                .amountUSD(dto.getAmountUSD())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "TZS")
                .paymentMethod(dto.getPaymentMethod())
                .transactionId(dto.getTransactionId())
                .paidAt(dto.getPaidAt() != null ? dto.getPaidAt() : LocalDateTime.now())
                .paidByName(dto.getPaidByName())
                .paidByPhone(dto.getPaidByPhone())
                .notes(dto.getNotes())
                .application(app)
                .invoice(invoice)
                .build();

        invoice.addPayment(payment);
        invoiceRepository.save(invoice);

        // Reconcile invoice + propagate to application
        invoiceService.reconcile(invoice.getInvoiceId());

        log.info("Payment {} recorded — invoice {} — application {}",
                ref, invoice.getInvoiceNumber(), app.getApplicationNumber());
        return paymentMapper.toDTO(payment);
    }

    // ── GEPG CALLBACK (IDEMPOTENT) ────────────────────────────────────────────

    @Override
    public PaymentDTO handleGepgCallback(String billId, String paymentRef,
                                         String amountPaid, String currency) {
        // Duplicate callback — return existing record silently
        if (paymentRepository.existsByPaymentReference(paymentRef)) {
            return paymentRepository.findByPaymentReference(paymentRef)
                    .map(paymentMapper::toDTO)
                    .orElseThrow();
        }

        Invoice invoice = invoiceRepository.findByInvoiceNumber(billId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice not found for GePG bill: " + billId));

        PaymentDTO dto = PaymentDTO.builder()
                .invoiceId(invoice.getInvoiceId())
                .applicationId(invoice.getApplication().getApplicationId())
                .amountTZS(new BigDecimal(amountPaid))
                .currency(currency)
                .paymentMethod(Payment.PaymentMethod.GEPG)
                .transactionId(paymentRef)
                .paidAt(LocalDateTime.now())
                .build();

        return recordPayment(dto);
    }

    // ── ATTACH PROOF ──────────────────────────────────────────────────────────

    @Override
    public PaymentDTO attachProof(Long paymentId, MultipartFile file) {
        Payment payment = findPaymentOrThrow(paymentId);

        String storedName = UUID.randomUUID() + getExtension(file.getOriginalFilename());
        Path dest = Paths.get(proofStoragePath, String.valueOf(paymentId), storedName);

        try {
            Files.createDirectories(dest.getParent());
            file.transferTo(dest.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Proof upload failed: " + e.getMessage(), e);
        }

        Attachment proof = Attachment.builder()
                .invoice(payment.getInvoice())
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .filePath(dest.toString())
                .fileSize(file.getSize())
                .fieldName("paymentProof")
                .type(Attachment.AttachmentType.PAYMENT)
                .verificationCheck(Attachment.VerificationCheck.PENDING)
                .build();

        attachmentRepository.save(proof);
        return paymentMapper.toDTO(payment);
    }

    // ── READS ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PaymentDTO findById(Long paymentId) {
        return paymentMapper.toDTO(findPaymentOrThrow(paymentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDTO> findByInvoice(Long invoiceId) {
        return paymentRepository.findByInvoice_InvoiceId(invoiceId)
                .stream().map(paymentMapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDTO> findByApplication(Long applicationId) {
        return paymentRepository.findByApplication_ApplicationId(applicationId)
                .stream().map(paymentMapper::toDTO).toList();
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private Payment findPaymentOrThrow(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + id));
    }

    private String generatePaymentReference() {
        Long seq = paymentRepository.nextPaymentSequence();
        return "PAY-%d-%06d".formatted(Year.now().getValue(), seq);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.'));
    }

    private void updateApplicationPaymentStatus(Application application) {
        List<Payment> payments = paymentRepository.findByApplicationApplicationIdOrderByPaidAtDesc(application.getApplicationId());

        BigDecimal totalPaidTZS = payments.stream()
                .map(Payment::getAmountTZS)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal due = application.getTotalAmountTZS() != null ? application.getTotalAmountTZS() : BigDecimal.ZERO;

        if (totalPaidTZS.compareTo(due) >= 0) {
            application.setPaymentStatus(Application.PaymentStatus.PAID);
        } else if (totalPaidTZS.compareTo(BigDecimal.ZERO) > 0) {
            application.setPaymentStatus(Application.PaymentStatus.WAIVED);
        } else {
            application.setPaymentStatus(Application.PaymentStatus.PENDING);
        }

        applicationRepository.save(application);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDTO> getPaymentsByApplication(Long applicationId) {
        return paymentRepository.findByApplicationApplicationIdOrderByPaidAtDesc(applicationId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDTO getPaymentByReference(String paymentReference) {
        Payment payment = paymentRepository.findByPaymentReference(paymentReference)
                .stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentReference));
        return mapToDTO(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDTO findByPaymentId(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        return mapToDTO(payment);
    }

    // Manual mapping (replace with MapStruct PaymentMapper if you create one)
    private PaymentDTO mapToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPaymentId(payment.getPaymentId());
        dto.setPaymentReference(payment.getPaymentReference());
        dto.setAmountTZS(payment.getAmountTZS());
        dto.setAmountUSD(payment.getAmountUSD());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        //dto.setPaymentMethodDisplay(payment.getPaymentMethod() != null ? payment.getPaymentMethod().getDisplayName() : null);
        dto.setTransactionId(payment.getTransactionId());
        dto.setPaidAt(payment.getPaidAt());
        dto.setReceiptNumber(payment.getReceiptNumber());
        dto.setApplicationId(payment.getApplication().getApplicationId());
        dto.setApplicationNumber(payment.getApplication().getApplicationNumber());
        dto.setPaidByName(payment.getPaidByName());
        dto.setPaidByPhone(payment.getPaidByPhone());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setCreatedBy(payment.getPaidByName());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .sorted((p1, p2) -> p2.getPaidAt().compareTo(p1.getPaidAt()))
                .map(paymentMapper::toDTO)
                .toList();
    }
}