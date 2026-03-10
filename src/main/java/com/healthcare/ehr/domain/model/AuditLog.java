package com.healthcare.ehr.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * AuditLog Entity - Tracks all access and modifications to patient records for compliance
 */
@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_patient_record_id", columnList = "patient_record_id"),
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_action_date", columnList = "action_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String patientRecordId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String userName;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AuditAction action;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String changedFields;

    @Column(columnDefinition = "TEXT")
    private String oldValue;

    @Column(columnDefinition = "TEXT")
    private String newValue;

    @Column(nullable = false)
    private String userRole;

    @Column(nullable = false)
    private String ipAddress;

    @Column(nullable = false, updatable = false)
    private LocalDateTime actionDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AuditStatus status;

    @PrePersist
    protected void onCreate() {
        actionDate = LocalDateTime.now();
        status = AuditStatus.SUCCESS;
    }

    public enum AuditAction {
        VIEW, CREATE, UPDATE, DELETE, EXPORT, SHARE, DOWNLOAD, LOGIN, LOGOUT
    }

    public enum AuditStatus {
        SUCCESS, FAILED, DENIED
    }
}

