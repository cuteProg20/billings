package com.samwel.srlis.compliance.audit;

import com.samwel.srlis.compliance.entity.AuditLog.AuditAction;
import com.samwel.srlis.compliance.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * TC-CM05-01: Audit log entry is created for every state-changing API call.
 * This aspect intercepts all @Transactional service methods in the compliance
 * package and fires an audit record after successful execution.
 *
 * Method-to-action mapping uses simple name matching.
 * For finer control, annotate service methods with @Audited(action = ...).
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogService auditLogService;

    /**
     * Intercepts all public methods in the compliance service impl package
     * that mutate state (identified by name prefix).
     */
    @AfterReturning(
            pointcut = "execution(public * com.samwel.srlis.compliance.service.impl.*ServiceImpl.*(..))",
            returning = "result")
    public void afterServiceMethod(JoinPoint jp, Object result) {
        String method = jp.getSignature().getName();
        AuditAction action = resolveAction(method);
        if (action == null) return;   // read-only method — skip

        String entityType = resolveEntityType(jp.getTarget().getClass().getSimpleName());
        String entityId   = extractEntityId(result);
        String performer  = currentUser();
        Long   performerId = currentUserId();
        String ip         = currentIp();

        try {
            auditLogService.record(action, entityType, entityId, performer, performerId, ip);
        } catch (Exception e) {
            log.error("[AUDIT] Failed to record audit entry for {}.{}: {}", entityType, method, e.getMessage());
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private AuditAction resolveAction(String method) {
        return switch (method) {
            case "submitActivity"   -> AuditAction.CPD_SUBMITTED;
            case "reviewActivity"   -> AuditAction.CPD_APPROVED;   // actual APPROVED/REJECTED determined by payload
            case "openCase"         -> AuditAction.CASE_OPENED;
            case "transitionStatus" -> AuditAction.CASE_STATUS_CHANGED;
            case "recordOutcome"    -> AuditAction.OUTCOME_RECORDED;
            case "attachDocument"   -> AuditAction.DOCUMENT_ATTACHED;
            default                 -> null;
        };
    }

    private String resolveEntityType(String simpleName) {
        if (simpleName.startsWith("CPD"))          return "CPDRecord";
        if (simpleName.startsWith("Disciplinary")) return "DisciplinaryCase";
        if (simpleName.startsWith("AuditLog"))     return "AuditLog";
        return simpleName;
    }

    private String extractEntityId(Object result) {
        if (result == null) return "unknown";
        try {
            // Works for any record/class that has an id() method
            var method = result.getClass().getMethod("id");
            Object val = method.invoke(result);
            return val != null ? val.toString() : "unknown";
        } catch (Exception e) {
            return result.getClass().getSimpleName();
        }
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof com.samwel.srlis.actor.entity.User u) return u.getUserId();
        return null;
    }

    private String currentIp() {
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            HttpServletRequest req = attrs.getRequest();
            String forwarded = req.getHeader("X-Forwarded-For");
            return forwarded != null ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }
}
