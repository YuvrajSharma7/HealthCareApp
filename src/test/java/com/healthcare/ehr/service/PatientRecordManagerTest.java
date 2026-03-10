package com.healthcare.ehr.service;

import com.healthcare.ehr.domain.model.AuditLog;
import com.healthcare.ehr.domain.model.PatientRecord;
import com.healthcare.ehr.repository.AuditLogRepository;
import com.healthcare.ehr.repository.PatientRecordRepository;
import com.healthcare.ehr.security.EncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * PatientRecordManager Unit Tests
 * Tests CRUD operations and data integrity
 */
@ExtendWith(MockitoExtension.class)
class PatientRecordManagerTest {

    @Mock
    private PatientRecordRepository patientRecordRepository;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private PatientRecordManager patientRecordManager;

    private PatientRecord testPatientRecord;
    private String testUserId;
    private String testUserName;
    private String testUserRole;

    @BeforeEach
    void setUp() {
        testPatientRecord = new PatientRecord();
        testPatientRecord.setId("test-record-1");
        testPatientRecord.setPatientId("P12345");
        testPatientRecord.setFirstName("John");
        testPatientRecord.setLastName("Doe");
        testPatientRecord.setEmail("john.doe@example.com");
        testPatientRecord.setPhoneNumber("1234567890");
        testPatientRecord.setAddress("123 Main St");
        testPatientRecord.setDateOfBirth("1990-01-01");

        testUserId = "U001";
        testUserName = "Dr. Smith";
        testUserRole = "DOCTOR";
    }

    @Test
    void testCreatePatientRecordSuccess() {
        // Arrange
        when(encryptionService.isEncryptionEnabled()).thenReturn(false);
        when(patientRecordRepository.save(any(PatientRecord.class))).thenReturn(testPatientRecord);

        // Act
        PatientRecord result = patientRecordManager.createPatientRecord(
                testPatientRecord, testUserId, testUserName, testUserRole
        );

        // Assert
        assertNotNull(result);
        assertEquals("P12345", result.getPatientId());
        assertEquals("John", result.getFirstName());
        verify(patientRecordRepository, times(1)).save(any(PatientRecord.class));
        verify(auditTrailService, times(1)).logAction(
                anyString(), anyString(), anyString(),
                any(AuditLog.AuditAction.class), anyString(), anyString(),
                any(AuditLog.AuditStatus.class)
        );
    }

    @Test
    void testCreatePatientRecordWithEncryption() {
        // Arrange
        when(encryptionService.isEncryptionEnabled()).thenReturn(true);
        when(encryptionService.encrypt(anyString())).thenAnswer(invocation -> "encrypted_" + invocation.getArgument(0));
        when(patientRecordRepository.save(any(PatientRecord.class))).thenReturn(testPatientRecord);

        // Act
        PatientRecord result = patientRecordManager.createPatientRecord(
                testPatientRecord, testUserId, testUserName, testUserRole
        );

        // Assert
        assertNotNull(result);
        verify(encryptionService, atLeast(3)).encrypt(anyString());
        verify(patientRecordRepository, times(1)).save(any(PatientRecord.class));
    }

    @Test
    void testGetPatientRecordByIdSuccess() {
        // Arrange
        when(patientRecordRepository.findById("test-record-1")).thenReturn(Optional.of(testPatientRecord));
        when(encryptionService.isEncryptionEnabled()).thenReturn(false);

        // Act
        Optional<PatientRecord> result = patientRecordManager.getPatientRecordById(
                "test-record-1", testUserId, testUserName, testUserRole
        );

        // Assert
        assertTrue(result.isPresent());
        assertEquals("P12345", result.get().getPatientId());
        verify(patientRecordRepository, times(1)).findById("test-record-1");
    }

    @Test
    void testGetPatientRecordByIdNotFound() {
        // Arrange
        when(patientRecordRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // Act
        Optional<PatientRecord> result = patientRecordManager.getPatientRecordById(
                "nonexistent", testUserId, testUserName, testUserRole
        );

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void testGetPatientRecordByIdWithDecryption() {
        // Arrange
        when(patientRecordRepository.findById("test-record-1")).thenReturn(Optional.of(testPatientRecord));
        when(encryptionService.isEncryptionEnabled()).thenReturn(true);
        when(encryptionService.decrypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Optional<PatientRecord> result = patientRecordManager.getPatientRecordById(
                "test-record-1", testUserId, testUserName, testUserRole
        );

        // Assert
        assertTrue(result.isPresent());
        verify(encryptionService, atLeast(3)).decrypt(anyString());
    }

    @Test
    void testDeletePatientRecordSuccess() {
        // Arrange
        doNothing().when(patientRecordRepository).deleteById("test-record-1");

        // Act
        patientRecordManager.deletePatientRecord("test-record-1", testUserId, testUserName, testUserRole);

        // Assert
        verify(patientRecordRepository, times(1)).deleteById("test-record-1");
        verify(auditTrailService, times(1)).logAction(
                anyString(), anyString(), anyString(),
                any(AuditLog.AuditAction.class), anyString(), anyString(),
                any(AuditLog.AuditStatus.class)
        );
    }

    @Test
    void testCreatePatientRecordThrowsException() {
        // Arrange
        when(patientRecordRepository.save(any(PatientRecord.class)))
                .thenThrow(new RuntimeException("Database error"));
        when(encryptionService.isEncryptionEnabled()).thenReturn(false);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                patientRecordManager.createPatientRecord(testPatientRecord, testUserId, testUserName, testUserRole)
        );
        verify(auditTrailService, times(1)).logAction(
                anyString(), anyString(), anyString(),
                eq(AuditLog.AuditAction.CREATE), anyString(), anyString(),
                eq(AuditLog.AuditStatus.FAILED)
        );
    }
}

