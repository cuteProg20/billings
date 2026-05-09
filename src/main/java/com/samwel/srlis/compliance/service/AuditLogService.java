package com.samwel.srlis.compliance.service;

import com.samwel.srlis.compliance.dto.AuditLogDto;
import com.samwel.srlis.compliance.entity.AuditLog.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;

public interface AuditLogService {

    /** TC-CM05-01: append one immutable entry. */
    void record(AuditAction action, String entityType, String entityId,
                String performedBy, Long performedById, String ipAddress,
                String payloadJson);

    void record(AuditAction action, String entityType, String entityId,
                String performedBy, Long performedById, String ipAddress);

    /** TC-CM05-03: paginated filtered query. */
    Page<AuditLogDto> query(String performedBy, AuditAction action, String entityType,
                            LocalDateTime from, LocalDateTime to, Pageable pageable);

    /** CM-05: export all matching entries as CSV bytes. */
    byte[] exportCsv(String performedBy, AuditAction action, String entityType,
                     LocalDateTime from, LocalDateTime to);
}
