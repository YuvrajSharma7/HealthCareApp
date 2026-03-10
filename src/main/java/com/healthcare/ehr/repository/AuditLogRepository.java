package com.healthcare.ehr.repository;

import com.healthcare.ehr.domain.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for AuditLog entity
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    List<AuditLog> findByPatientRecordId(String patientRecordId);

    List<AuditLog> findByUserId(String userId);

    @Query("SELECT a FROM AuditLog a WHERE a.patientRecordId = :patientRecordId AND a.actionDate BETWEEN :startDate AND :endDate")
    List<AuditLog> findByPatientRecordIdAndDateRange(
            @Param("patientRecordId") String patientRecordId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId AND a.action = :action")
    List<AuditLog> findByUserIdAndAction(
            @Param("userId") String userId,
            @Param("action") AuditLog.AuditAction action);

    @Query("SELECT a FROM AuditLog a WHERE a.actionDate BETWEEN :startDate AND :endDate ORDER BY a.actionDate DESC")
    List<AuditLog> findByActionDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.patientRecordId = :patientRecordId")
    long countAccessesForPatient(@Param("patientRecordId") String patientRecordId);
}

