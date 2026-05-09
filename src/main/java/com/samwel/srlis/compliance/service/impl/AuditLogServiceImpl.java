package com.samwel.srlis.compliance.service.impl;

import com.samwel.srlis.compliance.dto.AuditLogDto;
import com.samwel.srlis.compliance.entity.AuditLog;
import com.samwel.srlis.compliance.entity.AuditLog.AuditAction;
import com.samwel.srlis.compliance.mapper.AuditLogMapper;
import com.samwel.srlis.compliance.repository.AuditLogRepository;
import com.samwel.srlis.compliance.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditLogMapper mapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditAction action, String entityType, String entityId,
                       String performedBy, Long performedById, String ipAddress, String payloadJson) {
        AuditLog entry = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .performedBy(performedBy)
                .performedById(performedById)
                .ipAddress(ipAddress)
                .payload(payloadJson)
                .createdAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(entry);
        log.debug("[AUDIT] {} {}/{} by {} from {}", action, entityType, entityId, performedBy, ipAddress);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditAction action, String entityType, String entityId,
                       String performedBy, Long performedById, String ipAddress) {
        record(action, entityType, entityId, performedBy, performedById, ipAddress, null);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogDto> query(String performedBy, AuditAction action, String entityType,
                                   LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return auditLogRepository.findWithFilters(performedBy, action, entityType, from, to, pageable)
                .map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportCsv(String performedBy, AuditAction action, String entityType,
                             LocalDateTime from, LocalDateTime to) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {
            pw.println("ID,Action,Entity Type,Entity ID,Performed By,IP Address,Timestamp");
            Pageable page = PageRequest.of(0, 500);
            Page<AuditLog> result;
            do {
                result = auditLogRepository.findWithFilters(performedBy, action, entityType, from, to, page);
                result.getContent().forEach(a ->
                        pw.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                                a.getAuditLogId(), a.getAction(), a.getEntityType(), a.getEntityId(),
                                safe(a.getPerformedBy()), safe(a.getIpAddress()), a.getCreatedAt()));
                page = page.next();
            } while (result.hasNext());
        }
        return baos.toByteArray();
    }

    private String safe(String s) { return s == null ? "" : s.replace("\"", "\"\""); }
}
