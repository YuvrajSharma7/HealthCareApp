package com.healthcare.ehr.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import java.util.UUID;

/**
 * PatientRecordEventPublisher - Publishes patient record events for event-driven architecture
 * Enables decoupled communication between microservices using message brokers
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.cloud.stream.enabled", havingValue = "true", matchIfMissing = true)
public class PatientRecordEventPublisher {

    private final StreamBridge streamBridge;
    private static final String PATIENT_RECORD_TOPIC = "patient-record-events";

    /**
     * Publish a patient record event to the message broker
     */
    public void publishPatientRecordEvent(PatientRecordEvent event) {
        try {
            if (event.getEventId() == null) {
                event.setEventId(UUID.randomUUID().toString());
            }

            boolean success = streamBridge.send(PATIENT_RECORD_TOPIC, event);
            if (success) {
                log.info("Patient record event published successfully. Event ID: {}, Type: {}, Record ID: {}",
                        event.getEventId(), event.getEventType(), event.getRecordId());
            } else {
                log.warn("Failed to publish patient record event. Event ID: {}, Type: {}",
                        event.getEventId(), event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error publishing patient record event: {}", e.getMessage(), e);
        }
    }

    /**
     * Publish a record created event
     */
    public void publishRecordCreatedEvent(String recordId, String patientId, String userId,
                                         String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_CREATED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a record updated event
     */
    public void publishRecordUpdatedEvent(String recordId, String patientId, String userId,
                                         String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_UPDATED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a record deleted event
     */
    public void publishRecordDeletedEvent(String recordId, String patientId, String userId,
                                         String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_DELETED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a record accessed event
     */
    public void publishRecordAccessedEvent(String recordId, String patientId, String userId,
                                          String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.RECORD_ACCESSED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a diagnosis added event
     */
    public void publishDiagnosisAddedEvent(String recordId, String patientId, String userId,
                                          String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.DIAGNOSIS_ADDED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a medication added event
     */
    public void publishMedicationAddedEvent(String recordId, String patientId, String userId,
                                           String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.MEDICATION_ADDED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a lab result added event
     */
    public void publishLabResultAddedEvent(String recordId, String patientId, String userId,
                                          String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.LAB_RESULT_ADDED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a treatment started event
     */
    public void publishTreatmentStartedEvent(String recordId, String patientId, String userId,
                                            String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.TREATMENT_STARTED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }

    /**
     * Publish a treatment completed event
     */
    public void publishTreatmentCompletedEvent(String recordId, String patientId, String userId,
                                              String userName, String userRole, String description) {
        PatientRecordEvent event = new PatientRecordEvent(
                recordId, patientId, PatientRecordEvent.EventType.TREATMENT_COMPLETED,
                userId, userName, userRole, description
        );
        publishPatientRecordEvent(event);
    }
}


