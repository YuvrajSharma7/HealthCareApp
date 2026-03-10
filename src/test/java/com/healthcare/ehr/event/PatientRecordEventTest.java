package com.healthcare.ehr.event;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PatientRecordEvent Unit Tests
 * Tests the domain event model for event-driven architecture
 */
class PatientRecordEventTest {

    @Test
    void testEventCreation() {
        // Arrange & Act
        PatientRecordEvent event = new PatientRecordEvent();

        // Assert
        assertNotNull(event);
        assertNotNull(event.getTimestamp());
    }

    @Test
    void testEventWithParameters() {
        // Arrange & Act
        PatientRecordEvent event = new PatientRecordEvent(
                "record-1", "P12345", PatientRecordEvent.EventType.RECORD_CREATED,
                "U001", "Dr. Smith", "DOCTOR", "Record created"
        );

        // Assert
        assertEquals("record-1", event.getRecordId());
        assertEquals("P12345", event.getPatientId());
        assertEquals(PatientRecordEvent.EventType.RECORD_CREATED, event.getEventType());
        assertEquals("U001", event.getUserId());
        assertEquals("Dr. Smith", event.getUserName());
        assertEquals("DOCTOR", event.getUserRole());
        assertEquals("Record created", event.getDescription());
    }

    @Test
    void testEventTypeEnum() {
        // Assert all event types are available
        assertTrue(PatientRecordEvent.EventType.RECORD_CREATED != null);
        assertTrue(PatientRecordEvent.EventType.RECORD_UPDATED != null);
        assertTrue(PatientRecordEvent.EventType.RECORD_DELETED != null);
        assertTrue(PatientRecordEvent.EventType.RECORD_ACCESSED != null);
        assertTrue(PatientRecordEvent.EventType.RECORD_SHARED != null);
        assertTrue(PatientRecordEvent.EventType.DIAGNOSIS_ADDED != null);
        assertTrue(PatientRecordEvent.EventType.MEDICATION_ADDED != null);
        assertTrue(PatientRecordEvent.EventType.LAB_RESULT_ADDED != null);
        assertTrue(PatientRecordEvent.EventType.TREATMENT_STARTED != null);
        assertTrue(PatientRecordEvent.EventType.TREATMENT_COMPLETED != null);
    }

    @Test
    void testSettersAndGetters() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent();
        String eventId = "evt-001";
        String recordId = "record-1";
        String patientId = "P12345";

        // Act
        event.setEventId(eventId);
        event.setRecordId(recordId);
        event.setPatientId(patientId);
        event.setEventType(PatientRecordEvent.EventType.RECORD_UPDATED);
        event.setUserId("U001");
        event.setUserName("Dr. Smith");
        event.setUserRole("DOCTOR");
        event.setDescription("Test description");

        Object payload = new Object();
        event.setPayload(payload);

        // Assert
        assertEquals(eventId, event.getEventId());
        assertEquals(recordId, event.getRecordId());
        assertEquals(patientId, event.getPatientId());
        assertEquals(PatientRecordEvent.EventType.RECORD_UPDATED, event.getEventType());
        assertEquals("U001", event.getUserId());
        assertEquals("Dr. Smith", event.getUserName());
        assertEquals("DOCTOR", event.getUserRole());
        assertEquals("Test description", event.getDescription());
        assertEquals(payload, event.getPayload());
    }

    @Test
    void testEventTimestampIsAutoSet() {
        // Arrange & Act
        LocalDateTime beforeCreation = LocalDateTime.now();
        PatientRecordEvent event = new PatientRecordEvent();
        LocalDateTime afterCreation = LocalDateTime.now();

        // Assert
        assertNotNull(event.getTimestamp());
        assertTrue(event.getTimestamp().isAfter(beforeCreation.minusSeconds(1)));
        assertTrue(event.getTimestamp().isBefore(afterCreation.plusSeconds(1)));
    }

    @Test
    void testEventToString() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent(
                "record-1", "P12345", PatientRecordEvent.EventType.RECORD_CREATED,
                "U001", "Dr. Smith", "DOCTOR", "Test event"
        );

        // Act
        String eventString = event.toString();

        // Assert
        assertNotNull(eventString);
        assertTrue(eventString.contains("record-1"));
        assertTrue(eventString.contains("P12345"));
        assertTrue(eventString.contains("RECORD_CREATED"));
    }

    @Test
    void testEventSerializability() {
        // Arrange
        PatientRecordEvent event = new PatientRecordEvent(
                "record-1", "P12345", PatientRecordEvent.EventType.RECORD_CREATED,
                "U001", "Dr. Smith", "DOCTOR", "Test event"
        );

        // Assert - Check if implements Serializable interface
        assertTrue(event instanceof java.io.Serializable);
    }
}

