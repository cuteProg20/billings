package com.samwel.srlis.compliance.repository;

import com.samwel.srlis.compliance.entity.AuditLog;
import com.samwel.srlis.compliance.entity.AuditLog.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

/**
 * TC-CM05-02: DELETE blocked at DB level (trigger in V3 migration) and here in code.
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // ── Block all destructive operations ──────────────────────────────────────

    @Override
    default void deleteById(Long id) {
        throw new UnsupportedOperationException("Audit logs are immutable — delete is forbidden (TC-CM05-02)");
    }

    @Override
    default void delete(AuditLog entity) {
        throw new UnsupportedOperationException("Audit logs are immutable — delete is forbidden (TC-CM05-02)");
    }

    @Override
    default void deleteAll() {
        throw new UnsupportedOperationException("Audit logs are immutable — delete is forbidden (TC-CM05-02)");
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    Page<AuditLog> findByPerformedBy(String performedBy, Pageable pageable);

    Page<AuditLog> findByAction(AuditAction action, Pageable pageable);

    Page<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId, Pageable pageable);

    /**
     * TC-CM05-03: Date range filter — uses AuditableEntity#createdAt as the timestamp column.
     */
    @Query("""
            SELECT a FROM AuditLog a
            WHERE a.createdAt >= :from AND a.createdAt <= :to
            ORDER BY a.createdAt DESC
            """)
    Page<AuditLog> findByDateRange(
            @Param("from") LocalDateTime from,
            @Param("to")   LocalDateTime to,
            Pageable pageable);

    /**
     * Combined multi-field filter (TC-CM05-03 — admin trail viewer).
     * Null params are ignored (match-all semantics).
     */
    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:performedBy IS NULL OR a.performedBy = :performedBy)
              AND (:action       IS NULL OR a.action = :action)
              AND (:entityType   IS NULL OR a.entityType = :entityType)
              AND (:from         IS NULL OR a.createdAt >= :from)
              AND (:to           IS NULL OR a.createdAt <= :to)
            ORDER BY a.createdAt DESC
            """)
    Page<AuditLog> findWithFilters(
            @Param("performedBy") String performedBy,
            @Param("action")      AuditAction action,
            @Param("entityType")  String entityType,
            @Param("from")        LocalDateTime from,
            @Param("to")          LocalDateTime to,
            Pageable pageable);
}
