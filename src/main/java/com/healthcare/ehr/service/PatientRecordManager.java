package com.healthcare.ehr.service;

import com.healthcare.ehr.domain.model.*;
import com.healthcare.ehr.repository.PatientRecordRepository;
import com.healthcare.ehr.security.EncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * PatientRecordManager - Manages CRUD operations for patient records
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PatientRecordManager {

    private final PatientRecordRepository patientRecordRepository;
    private final AuditTrailService auditTrailService;
    private final EncryptionService encryptionService;

    /**
     * Create a new patient record
     */
    public PatientRecord createPatientRecord(PatientRecord patientRecord, String userId, String userName, String userRole) {
        log.info("Creating new patient record for patient: {}", patientRecord.getPatientId());

        try {
            // Encrypt sensitive fields
            if (encryptionService.isEncryptionEnabled()) {
                patientRecord.setEmail(encryptionService.encrypt(patientRecord.getEmail()));
                patientRecord.setPhoneNumber(encryptionService.encrypt(patientRecord.getPhoneNumber()));
                patientRecord.setAddress(encryptionService.encrypt(patientRecord.getAddress()));
            }

            patientRecord.setCreatedBy(userName);
            patientRecord.setLastModifiedBy(userName);
            PatientRecord savedRecord = patientRecordRepository.save(patientRecord);

            // Log audit trail
            auditTrailService.logAction(
                    savedRecord.getId(),
                    userId,
                    userName,
                    AuditLog.AuditAction.CREATE,
                    "Patient record created",
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );

            log.info("Patient record created successfully with ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            log.error("Error creating patient record: {}", e.getMessage());
            auditTrailService.logAction(
                    patientRecord.getId(),
                    userId,
                    userName,
                    AuditLog.AuditAction.CREATE,
                    "Failed to create patient record",
                    userRole,
                    AuditLog.AuditStatus.FAILED
            );
            throw new RuntimeException("Failed to create patient record", e);
        }
    }

    /**
     * Get patient record by ID
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "patientRecords", key = "#recordId")
    public Optional<PatientRecord> getPatientRecordById(String recordId, String userId, String userName, String userRole) {
        log.info("Retrieving patient record with ID: {}", recordId);

        Optional<PatientRecord> record = patientRecordRepository.findById(recordId);

        if (record.isPresent()) {
            // Decrypt sensitive fields
            PatientRecord patientRecord = record.get();
            if (encryptionService.isEncryptionEnabled()) {
                patientRecord.setEmail(encryptionService.decrypt(patientRecord.getEmail()));
                patientRecord.setPhoneNumber(encryptionService.decrypt(patientRecord.getPhoneNumber()));
                patientRecord.setAddress(encryptionService.decrypt(patientRecord.getAddress()));
            }

            // Log audit trail
            auditTrailService.logAction(
                    recordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.VIEW,
                    "Patient record accessed",
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );

            return Optional.of(patientRecord);
        }

        return Optional.empty();
    }

    /**
     * Get patient record by patient ID
     */
    @Transactional(readOnly = true)
    public Optional<PatientRecord> getPatientRecordByPatientId(String patientId, String userId, String userName, String userRole) {
        log.info("Retrieving patient record for patient: {}", patientId);

        Optional<PatientRecord> record = patientRecordRepository.findByPatientId(patientId);

        if (record.isPresent()) {
            PatientRecord patientRecord = record.get();
            if (encryptionService.isEncryptionEnabled()) {
                patientRecord.setEmail(encryptionService.decrypt(patientRecord.getEmail()));
                patientRecord.setPhoneNumber(encryptionService.decrypt(patientRecord.getPhoneNumber()));
                patientRecord.setAddress(encryptionService.decrypt(patientRecord.getAddress()));
            }

            auditTrailService.logAction(
                    patientRecord.getId(),
                    userId,
                    userName,
                    AuditLog.AuditAction.VIEW,
                    "Patient record accessed by patient ID",
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );

            return Optional.of(patientRecord);
        }

        return Optional.empty();
    }

    /**
     * Update patient record
     */
    public PatientRecord updatePatientRecord(String recordId, PatientRecord updatedRecord, String userId, String userName, String userRole) {
        log.info("Updating patient record with ID: {}", recordId);

        Optional<PatientRecord> existingRecord = patientRecordRepository.findById(recordId);

        if (existingRecord.isPresent()) {
            PatientRecord record = existingRecord.get();

            // Update fields
            record.setFirstName(updatedRecord.getFirstName());
            record.setLastName(updatedRecord.getLastName());
            record.setPhoneNumber(encryptionService.isEncryptionEnabled() ?
                    encryptionService.encrypt(updatedRecord.getPhoneNumber()) : updatedRecord.getPhoneNumber());
            record.setAddress(encryptionService.isEncryptionEnabled() ?
                    encryptionService.encrypt(updatedRecord.getAddress()) : updatedRecord.getAddress());
            record.setMedicalHistory(updatedRecord.getMedicalHistory());
            record.setAllergies(updatedRecord.getAllergies());
            record.setLastModifiedBy(userName);

            PatientRecord savedRecord = patientRecordRepository.save(record);

            // Log audit trail
            auditTrailService.logAction(
                    recordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.UPDATE,
                    "Patient record updated",
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );

            log.info("Patient record updated successfully with ID: {}", recordId);
            return savedRecord;
        }

        throw new RuntimeException("Patient record not found with ID: " + recordId);
    }

    /**
     * Delete patient record
     */
    public void deletePatientRecord(String recordId, String userId, String userName, String userRole) {
        log.info("Deleting patient record with ID: {}", recordId);

        if (patientRecordRepository.existsById(recordId)) {
            patientRecordRepository.deleteById(recordId);

            auditTrailService.logAction(
                    recordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.DELETE,
                    "Patient record deleted",
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );

            log.info("Patient record deleted successfully with ID: {}", recordId);
        } else {
            throw new RuntimeException("Patient record not found with ID: " + recordId);
        }
    }

    /**
     * Search patient records
     */
    @Transactional(readOnly = true)
    public List<PatientRecord> searchPatients(String searchTerm) {
        log.info("Searching for patients with term: {}", searchTerm);
        return patientRecordRepository.searchPatients(searchTerm);
    }

    /**
     * Get all active patient records
     */
    @Transactional(readOnly = true)
    public List<PatientRecord> getAllActivePatients() {
        log.info("Retrieving all active patient records");
        return patientRecordRepository.findByStatus(PatientRecord.RecordStatus.ACTIVE);
    }

    /**
     * Get total count of active patients
     */
    @Transactional(readOnly = true)
    public long getActivePatientCount() {
        return patientRecordRepository.countByStatus(PatientRecord.RecordStatus.ACTIVE);
    }

    /**
     * Search patient records asynchronously
     */
    public CompletableFuture<List<PatientRecord>> searchPatientsAsync(String searchTerm) {
        return CompletableFuture.supplyAsync(() -> searchPatients(searchTerm));
    }

    /**
     * Get all active patient records asynchronously
     */
    public CompletableFuture<List<PatientRecord>> getAllActivePatientsAsync() {
        return CompletableFuture.supplyAsync(this::getAllActivePatients);
    }
}
