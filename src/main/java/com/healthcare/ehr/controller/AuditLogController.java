package com.healthcare.ehr.controller;

import com.healthcare.ehr.domain.model.AuditLog;
import com.healthcare.ehr.dto.ResponseDTO;
import com.healthcare.ehr.service.AuditTrailService;
import com.healthcare.ehr.repository.UserRepository;
import com.healthcare.ehr.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * AuditLogController - Handles audit trail and compliance logging endpoints
 */
@Slf4j
@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditTrailService auditTrailService;
    private final UserRepository userRepository;

    /**
     * GET /audit/patient/{recordId} - Get audit logs for a specific patient record
     */
    @GetMapping("/patient/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<List<AuditLog>>> getPatientAuditLogs(
            @PathVariable String recordId) {
        log.info("Retrieving audit logs for patient record: {}", recordId);

        try {
            List<AuditLog> auditLogs = auditTrailService.getPatientAuditLogs(recordId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Audit logs retrieved successfully", auditLogs));
        } catch (Exception e) {
            log.error("Error retrieving audit logs: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /audit/user/{userId} - Get audit logs for a specific user
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<List<AuditLog>>> getUserAuditLogs(
            @PathVariable String userId) {
        log.info("Retrieving audit logs for user: {}", userId);

        try {
            List<AuditLog> auditLogs = auditTrailService.getUserAuditLogs(userId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "User audit logs retrieved successfully", auditLogs));
        } catch (Exception e) {
            log.error("Error retrieving user audit logs: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /audit/date-range - Get audit logs for a date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<List<AuditLog>>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Retrieving audit logs for date range: {} to {}", startDate, endDate);

        try {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

            List<AuditLog> auditLogs = auditTrailService.getAuditLogsByDateRange(startDateTime, endDateTime);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Audit logs retrieved for date range successfully", auditLogs));
        } catch (Exception e) {
            log.error("Error retrieving audit logs for date range: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /audit/patient/{recordId}/access-count - Get total access count for patient record
     */
    @GetMapping("/patient/{recordId}/access-count")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<Long>> getAccessCountForPatient(
            @PathVariable String recordId) {
        log.info("Retrieving access count for patient record: {}", recordId);

        try {
            long accessCount = auditTrailService.countAccessesForPatient(recordId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Access count retrieved successfully", accessCount));
        } catch (Exception e) {
            log.error("Error retrieving access count: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /audit/compliance-report - Generate compliance report
     */
    @GetMapping("/compliance-report")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<String>> generateComplianceReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating compliance report");

        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() :
                    LocalDateTime.now().minusMonths(1);
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) :
                    LocalDateTime.now();

            List<AuditLog> auditLogs = auditTrailService.getAuditLogsByDateRange(start, end);

            StringBuilder report = new StringBuilder();
            report.append("COMPLIANCE REPORT\n");
            report.append("==================\n");
            report.append("Period: ").append(start).append(" to ").append(end).append("\n");
            report.append("Total Activities: ").append(auditLogs.size()).append("\n\n");

            // Group by action
            auditLogs.stream()
                    .collect(java.util.stream.Collectors.groupingBy(AuditLog::getAction,
                            java.util.stream.Collectors.counting()))
                    .forEach((action, count) -> report.append(action).append(": ").append(count).append("\n"));

            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Compliance report generated successfully", report.toString()));
        } catch (Exception e) {
            log.error("Error generating compliance report: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * Helper method to get current user
     */
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
}

