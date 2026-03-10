package com.healthcare.ehr.repository;

import com.healthcare.ehr.domain.model.PatientRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for PatientRecord entity
 */
@Repository
public interface PatientRecordRepository extends JpaRepository<PatientRecord, String> {

    Optional<PatientRecord> findByPatientId(String patientId);

    Optional<PatientRecord> findByEmail(String email);

    List<PatientRecord> findByFirstNameContainingIgnoreCase(String firstName);

    List<PatientRecord> findByLastNameContainingIgnoreCase(String lastName);

    @Query("SELECT p FROM PatientRecord p WHERE " +
            "LOWER(p.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "p.patientId = :searchTerm OR " +
            "p.email = :searchTerm")
    List<PatientRecord> searchPatients(@Param("searchTerm") String searchTerm);

    @Query("SELECT p FROM PatientRecord p WHERE p.createdDate BETWEEN :startDate AND :endDate")
    List<PatientRecord> findByCreatedDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p FROM PatientRecord p WHERE p.status = :status")
    List<PatientRecord> findByStatus(@Param("status") PatientRecord.RecordStatus status);

    @Query("SELECT COUNT(p) FROM PatientRecord p WHERE p.status = :status")
    long countByStatus(@Param("status") PatientRecord.RecordStatus status);
}

