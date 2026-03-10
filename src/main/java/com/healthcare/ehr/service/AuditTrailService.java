package com.healthcare.ehr.service;

import com.healthcare.ehr.domain.model.AuditLog;
import com.healthcare.ehr.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AuditTrailService - Implements audit logging for compliance and security
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuditTrailService {

    private final AuditLogRepository auditLogRepository;

    @Value("${app.audit.enableAuditTrail:true}")
    private boolean auditEnabled;

    /**
     * Log an action to audit trail asynchronously
     */
    @Async
    public void logAction(String patientRecordId, String userId, String userName,
                         AuditLog.AuditAction action, String description,
                         String userRole, AuditLog.AuditStatus status) {
        if (!auditEnabled) {
            return;
        }

        try {
            String ipAddress = getClientIpAddress();

            AuditLog auditLog = AuditLog.builder()
                    .patientRecordId(patientRecordId)
                    .userId(userId)
                    .userName(userName)
                    .action(action)
                    .description(description)
                    .userRole(userRole)
                    .ipAddress(ipAddress)
                    .status(status)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created for action: {} on record: {}", action, patientRecordId);
        } catch (Exception e) {
            log.error("Error creating audit log: {}", e.getMessage());
        }
    }

    /**
     * Get audit logs for a specific patient record
     */
    public List<AuditLog> getPatientAuditLogs(String patientRecordId) {
        return auditLogRepository.findByPatientRecordId(patientRecordId);
    }

    /**
     * Get audit logs for a specific user
     */
    public List<AuditLog> getUserAuditLogs(String userId) {
        return auditLogRepository.findByUserId(userId);
    }

    /**
     * Get audit logs for a date range
     */
    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByActionDateBetween(startDate, endDate);
    }

    /**
     * Count accesses for a patient record
     */
    public long countAccessesForPatient(String patientRecordId) {
        return auditLogRepository.countAccessesForPatient(patientRecordId);
    }

    /**
     * Get client IP address from request
     */
    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String clientIp = attributes.getRequest().getHeader("X-Forwarded-For");
                if (clientIp == null || clientIp.isEmpty()) {
                    clientIp = attributes.getRequest().getRemoteAddr();
                }
                return clientIp;
            }
        } catch (Exception e) {
            log.warn("Could not retrieve client IP address: {}", e.getMessage());
        }
        return "UNKNOWN";
    }
}
