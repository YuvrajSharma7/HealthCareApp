package com.healthcare.ehr.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.stream.function.StreamBridge;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * PatientRecordEventPublisher Unit Tests
 * Tests event publishing for event-driven architecture
 */
@ExtendWith(MockitoExtension.class)
class PatientRecordEventPublisherTest {

    @Mock
    private StreamBridge streamBridge;

    @InjectMocks
    private PatientRecordEventPublisher eventPublisher;

    private String recordId;
    private String patientId;
    private String userId;
    private String userName;
    private String userRole;

    @BeforeEach
    void setUp() {
        recordId = "test-record-1";
        patientId = "P12345";
        userId = "U001";
        userName = "Dr. Smith";
        userRole = "DOCTOR";
    }

    @Test
    void testPublishPatientRecordEventSuccess() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_CREATED,
                userId, userName, userRole, "Test record creation"
        );
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishPatientRecordEvent(event);

        // Assert
        assertNotNull(event.getEventId());
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishRecordCreatedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishRecordCreatedEvent(recordId, patientId, userId, userName, userRole, "Record created");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishRecordUpdatedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishRecordUpdatedEvent(recordId, patientId, userId, userName, userRole, "Record updated");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishRecordDeletedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishRecordDeletedEvent(recordId, patientId, userId, userName, userRole, "Record deleted");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishRecordAccessedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishRecordAccessedEvent(recordId, patientId, userId, userName, userRole, "Record accessed");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishDiagnosisAddedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishDiagnosisAddedEvent(recordId, patientId, userId, userName, userRole, "Diagnosis added");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishMedicationAddedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishMedicationAddedEvent(recordId, patientId, userId, userName, userRole, "Medication added");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishLabResultAddedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishLabResultAddedEvent(recordId, patientId, userId, userName, userRole, "Lab result added");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishTreatmentStartedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishTreatmentStartedEvent(recordId, patientId, userId, userName, userRole, "Treatment started");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testPublishTreatmentCompletedEvent() {
        // Arrange
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishTreatmentCompletedEvent(recordId, patientId, userId, userName, userRole, "Treatment completed");

        // Assert
        verify(streamBridge, times(1)).send(anyString(), any(PatientRecordEvent.class));
    }

    @Test
    void testEventIdGenerationWhenNull() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent();
        event.setRecordId(recordId);
        event.setPatientId(patientId);
        event.setEventType(PatientRecordEvent.EventType.RECORD_CREATED);
        assertNull(event.getEventId());

        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(true);

        // Act
        eventPublisher.publishPatientRecordEvent(event);

        // Assert
        assertNotNull(event.getEventId());
    }

    @Test
    void testEventTimestampIsSet() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_CREATED,
                userId, userName, userRole, "Test"
        );

        // Assert
        assertNotNull(event.getTimestamp());
        assertTrue(event.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
        assertTrue(event.getTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
    }

    @Test
    void testPublishEventFailure() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_CREATED,
                userId, userName, userRole, "Test"
        );
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class))).thenReturn(false);

        // Act & Assert - Should not throw exception
        assertDoesNotThrow(() -> eventPublisher.publishPatientRecordEvent(event));
    }

    @Test
    void testPublishEventWithException() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_CREATED,
                userId, userName, userRole, "Test"
        );
        when(streamBridge.send(anyString(), any(PatientRecordEvent.class)))
                .thenThrow(new RuntimeException("Stream error"));

        // Act & Assert - Should not throw exception (handled internally)
        assertDoesNotThrow(() -> eventPublisher.publishPatientRecordEvent(event));
    }
}

