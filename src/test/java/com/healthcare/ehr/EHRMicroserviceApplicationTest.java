package com.healthcare.ehr;

import com.healthcare.ehr.domain.model.PatientRecord;
import com.healthcare.ehr.repository.PatientRecordRepository;
import com.healthcare.ehr.service.PatientRecordManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Integration tests for EHR Microservice
 * Tests interactions between multiple components
 */
@SpringBootTest(properties = {
        "spring.cloud.stream.enabled=false",
        "spring.rabbitmq.enabled=false"
})
@ActiveProfiles("test")
class EHRMicroserviceApplicationTest {

    @Autowired
    private PatientRecordManager patientRecordManager;

    @MockBean
    private PatientRecordRepository patientRecordRepository;

    private PatientRecord testPatientRecord;

    @BeforeEach
    void setUp() {
        testPatientRecord = new PatientRecord();
        testPatientRecord.setId("test-record-1");
        testPatientRecord.setPatientId("P12345");
        testPatientRecord.setFirstName("John");
        testPatientRecord.setLastName("Doe");
        testPatientRecord.setEmail("john@example.com");
        testPatientRecord.setPhoneNumber("1234567890");
        testPatientRecord.setAddress("123 Main St");
        testPatientRecord.setDateOfBirth("1990-01-01");
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testApplicationContextLoads() {
        assertNotNull(patientRecordManager);
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testCreateAndRetrievePatientRecord() {
        // Arrange
        when(patientRecordRepository.save(any(PatientRecord.class))).thenReturn(testPatientRecord);
        when(patientRecordRepository.findById("test-record-1")).thenReturn(Optional.of(testPatientRecord));

        // Act
        PatientRecord created = patientRecordManager.createPatientRecord(
                testPatientRecord, "U001", "Dr. Smith", "DOCTOR"
        );
        Optional<PatientRecord> retrieved = patientRecordManager.getPatientRecordById(
                "test-record-1", "U001", "Dr. Smith", "DOCTOR"
        );

        // Assert
        assertNotNull(created);
        assertTrue(retrieved.isPresent());
        assertEquals("P12345", retrieved.get().getPatientId());
    }

    @Test
    void testApplicationContextBootstrap() {
        // This test verifies that the application context can be bootstrapped
        // and that all beans are properly configured
        assertNotNull(patientRecordManager);
    }
}

