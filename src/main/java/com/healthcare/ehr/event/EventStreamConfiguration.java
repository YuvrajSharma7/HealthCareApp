package com.healthcare.ehr.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.function.Consumer;

/**
 * EventStreamConfiguration - Configures message consumers for event-driven architecture
 * Implements Spring Cloud Stream bindings for processing patient record events
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.cloud.stream.enabled", havingValue = "true", matchIfMissing = true)
public class EventStreamConfiguration {

    /**
     * Consumer bean for processing patient record events
     */
    @Bean
    public Consumer<PatientRecordEvent> patientRecordEventConsumer() {
        return event -> {
            log.info("Processing patient record event. Event ID: {}, Type: {}, Record ID: {}, Patient ID: {}",
                    event.getEventId(), event.getEventType(), event.getRecordId(), event.getPatientId());

            try {
                switch (event.getEventType()) {
                    case RECORD_CREATED:
                        handleRecordCreated(event);
                        break;
                    case RECORD_UPDATED:
                        handleRecordUpdated(event);
                        break;
                    case RECORD_DELETED:
                        handleRecordDeleted(event);
                        break;
                    case RECORD_ACCESSED:
                        handleRecordAccessed(event);
                        break;
                    case DIAGNOSIS_ADDED:
                        handleDiagnosisAdded(event);
                        break;
                    case MEDICATION_ADDED:
                        handleMedicationAdded(event);
                        break;
                    case LAB_RESULT_ADDED:
                        handleLabResultAdded(event);
                        break;
                    case TREATMENT_STARTED:
                        handleTreatmentStarted(event);
                        break;
                    case TREATMENT_COMPLETED:
                        handleTreatmentCompleted(event);
                        break;
                    default:
                        log.warn("Unknown event type: {}", event.getEventType());
                }
                log.info("Patient record event processed successfully. Event ID: {}", event.getEventId());
            } catch (Exception e) {
                log.error("Error processing patient record event: {}", e.getMessage(), e);
            }
        };
    }

    private void handleRecordCreated(PatientRecordEvent event) {
        log.debug("Handling RECORD_CREATED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for record creation can be added here
    }

    private void handleRecordUpdated(PatientRecordEvent event) {
        log.debug("Handling RECORD_UPDATED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for record update can be added here
    }

    private void handleRecordDeleted(PatientRecordEvent event) {
        log.debug("Handling RECORD_DELETED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for record deletion can be added here
    }

    private void handleRecordAccessed(PatientRecordEvent event) {
        log.debug("Handling RECORD_ACCESSED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for record access can be added here
    }

    private void handleDiagnosisAdded(PatientRecordEvent event) {
        log.debug("Handling DIAGNOSIS_ADDED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for diagnosis addition can be added here
    }

    private void handleMedicationAdded(PatientRecordEvent event) {
        log.debug("Handling MEDICATION_ADDED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for medication addition can be added here
    }

    private void handleLabResultAdded(PatientRecordEvent event) {
        log.debug("Handling LAB_RESULT_ADDED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for lab result addition can be added here
    }

    private void handleTreatmentStarted(PatientRecordEvent event) {
        log.debug("Handling TREATMENT_STARTED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for treatment start can be added here
    }

    private void handleTreatmentCompleted(PatientRecordEvent event) {
        log.debug("Handling TREATMENT_COMPLETED event. Record ID: {}, Patient ID: {}, User: {}",
                event.getRecordId(), event.getPatientId(), event.getUserName());
        // Business logic for treatment completion can be added here
    }
}

