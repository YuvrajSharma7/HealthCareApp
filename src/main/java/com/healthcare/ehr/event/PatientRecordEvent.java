package com.healthcare.ehr.event;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * PatientRecordEvent - Domain event for patient record operations
 * Supports event-driven architecture for decoupled microservices
 */
public class PatientRecordEvent implements Serializable {

    public static final long serialVersionUID = 1L;

    private String eventId;
    private String recordId;
    private String patientId;
    private EventType eventType;
    private String userId;
    private String userName;
    private String userRole;
    private String description;
    private LocalDateTime timestamp;
    private Object payload;

    public enum EventType {
        RECORD_CREATED,
        RECORD_UPDATED,
        RECORD_DELETED,
        RECORD_ACCESSED,
        RECORD_SHARED,
        DIAGNOSIS_ADDED,
        MEDICATION_ADDED,
        LAB_RESULT_ADDED,
        TREATMENT_STARTED,
        TREATMENT_COMPLETED
    }

    public PatientRecordEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public PatientRecordEvent(String recordId, String patientId, EventType eventType,
                             String userId, String userName, String userRole,
                             String description) {
        this();
        this.recordId = recordId;
        this.patientId = patientId;
        this.eventType = eventType;
        this.userId = userId;
        this.userName = userName;
        this.userRole = userRole;
        this.description = description;
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "PatientRecordEvent{" +
                "eventId='" + eventId + '\'' +
                ", recordId='" + recordId + '\'' +
                ", patientId='" + patientId + '\'' +
                ", eventType=" + eventType +
                ", userId='" + userId + '\'' +
                ", userName='" + userName + '\'' +
                ", userRole='" + userRole + '\'' +
                ", description='" + description + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}

