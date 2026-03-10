package com.healthcare.ehr.service;

import com.healthcare.ehr.domain.model.*;
import com.healthcare.ehr.repository.PatientRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * InteroperabilityHandler - Enables secure data exchange between healthcare systems
 * Supports FHIR and HL7 standards for seamless interoperability
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InteroperabilityHandler {

    private final PatientRecordRepository patientRecordRepository;
    private final AuditTrailService auditTrailService;

    /**
     * Convert PatientRecord to FHIR format
     */
    public String convertToFHIRFormat(PatientRecord patientRecord) {
        log.info("Converting patient record to FHIR format for patient: {}", patientRecord.getPatientId());

        try {
            // Build FHIR JSON representation
            StringBuilder fhirJson = new StringBuilder();
            fhirJson.append("{\"resourceType\": \"Patient\",");
            fhirJson.append("\"id\": \"").append(patientRecord.getId()).append("\",");
            fhirJson.append("\"identifier\": [{\"system\": \"http://healthcare.provider/patientId\",");
            fhirJson.append("\"value\": \"").append(patientRecord.getPatientId()).append("\"}],");
            fhirJson.append("\"name\": [{\"given\": \"").append(patientRecord.getFirstName()).append("\",");
            fhirJson.append("\"family\": \"").append(patientRecord.getLastName()).append("\"}],");
            fhirJson.append("\"telecom\": [{\"system\": \"email\", \"value\": \"").append(patientRecord.getEmail()).append("\"},");
            fhirJson.append("{\"system\": \"phone\", \"value\": \"").append(patientRecord.getPhoneNumber()).append("\"}],");
            fhirJson.append("\"gender\": \"").append(patientRecord.getGender().toLowerCase()).append("\",");
            fhirJson.append("\"birthDate\": \"").append(patientRecord.getDateOfBirth()).append("\",");
            fhirJson.append("\"address\": [{\"text\": \"").append(patientRecord.getAddress()).append("\"}],");
            fhirJson.append("\"contact\": [{\"relationship\": [{\"coding\": [{\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0131\",");
            fhirJson.append("\"code\": \"E\"}]}]}]}");

            log.info("Patient record successfully converted to FHIR format");
            return fhirJson.toString();
        } catch (Exception e) {
            log.error("Error converting patient record to FHIR format: {}", e.getMessage());
            throw new RuntimeException("FHIR conversion failed", e);
        }
    }

    /**
     * Convert PatientRecord to HL7 format
     */
    public String convertToHL7Format(PatientRecord patientRecord) {
        log.info("Converting patient record to HL7 format for patient: {}", patientRecord.getPatientId());

        try {
            // Build HL7 message
            StringBuilder hl7Message = new StringBuilder();
            hl7Message.append("MSH|^~\\&|EHRSystem|Provider|EHRSystem|Provider|");
            hl7Message.append(java.time.LocalDateTime.now()).append("||ADT^A01|");
            hl7Message.append(java.util.UUID.randomUUID()).append("|P|2.5\r");

            hl7Message.append("PID|1||").append(patientRecord.getPatientId()).append("||");
            hl7Message.append(patientRecord.getLastName()).append("^").append(patientRecord.getFirstName());
            hl7Message.append("||").append(patientRecord.getDateOfBirth()).append("|");
            hl7Message.append(patientRecord.getGender()).append("||");
            hl7Message.append(patientRecord.getBloodType()).append("||");
            hl7Message.append(patientRecord.getAddress()).append("||");
            hl7Message.append(patientRecord.getPhoneNumber()).append("||");
            hl7Message.append(patientRecord.getEmail());

            log.info("Patient record successfully converted to HL7 format");
            return hl7Message.toString();
        } catch (Exception e) {
            log.error("Error converting patient record to HL7 format: {}", e.getMessage());
            throw new RuntimeException("HL7 conversion failed", e);
        }
    }

    /**
     * Export patient record for external provider
     */
    public String exportPatientRecord(String patientRecordId, String format, String userId, String userName, String userRole) {
        log.info("Exporting patient record in {} format for external provider", format);

        try {
            PatientRecord record = patientRecordRepository.findById(patientRecordId)
                    .orElseThrow(() -> new RuntimeException("Patient record not found"));

            String exportedData;
            if ("FHIR".equalsIgnoreCase(format)) {
                exportedData = convertToFHIRFormat(record);
            } else if ("HL7".equalsIgnoreCase(format)) {
                exportedData = convertToHL7Format(record);
            } else {
                throw new RuntimeException("Unsupported export format: " + format);
            }

            // Log export action
            auditTrailService.logAction(
                    patientRecordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.EXPORT,
                    "Patient record exported in " + format + " format",
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );

            log.info("Patient record exported successfully in {} format", format);
            return exportedData;
        } catch (Exception e) {
            log.error("Error exporting patient record: {}", e.getMessage());
            auditTrailService.logAction(
                    patientRecordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.EXPORT,
                    "Failed to export patient record",
                    userRole,
                    AuditLog.AuditStatus.FAILED
            );
            throw new RuntimeException("Export failed", e);
        }
    }

    /**
     * Share patient record with external healthcare provider
     */
    public void sharePatientRecord(String patientRecordId, String providerId, String providerName,
                                   String userId, String userName, String userRole) {
        log.info("Sharing patient record with external provider: {}", providerName);

        try {
            PatientRecord record = patientRecordRepository.findById(patientRecordId)
                    .orElseThrow(() -> new RuntimeException("Patient record not found"));

            // In real scenario, this would push data to external provider's API
            log.info("Patient record shared with provider: {}", providerName);

            auditTrailService.logAction(
                    patientRecordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.SHARE,
                    "Patient record shared with provider: " + providerName,
                    userRole,
                    AuditLog.AuditStatus.SUCCESS
            );
        } catch (Exception e) {
            log.error("Error sharing patient record: {}", e.getMessage());
            auditTrailService.logAction(
                    patientRecordId,
                    userId,
                    userName,
                    AuditLog.AuditAction.SHARE,
                    "Failed to share patient record with provider",
                    userRole,
                    AuditLog.AuditStatus.FAILED
            );
            throw new RuntimeException("Share failed", e);
        }
    }

    /**
     * Get all diagnoses for patient in structured format
     */
    public List<Diagnosis> getDiagnosesInStandardFormat(String patientRecordId) {
        PatientRecord record = patientRecordRepository.findById(patientRecordId)
                .orElseThrow(() -> new RuntimeException("Patient record not found"));
        return record.getDiagnoses();
    }

    /**
     * Get all medications for patient in structured format
     */
    public List<Medication> getMedicationsInStandardFormat(String patientRecordId) {
        PatientRecord record = patientRecordRepository.findById(patientRecordId)
                .orElseThrow(() -> new RuntimeException("Patient record not found"));
        return record.getMedications();
    }

    /**
     * Get all treatments for patient in structured format
     */
    public List<Treatment> getTreatmentsInStandardFormat(String patientRecordId) {
        PatientRecord record = patientRecordRepository.findById(patientRecordId)
                .orElseThrow(() -> new RuntimeException("Patient record not found"));
        return record.getTreatments();
    }

    /**
     * Get all lab results for patient in structured format
     */
    public List<LabResult> getLabResultsInStandardFormat(String patientRecordId) {
        PatientRecord record = patientRecordRepository.findById(patientRecordId)
                .orElseThrow(() -> new RuntimeException("Patient record not found"));
        return record.getLabResults();
    }

    /**
     * Convert PatientRecord to FHIR format asynchronously
     */
    public CompletableFuture<String> convertToFHIRFormatAsync(PatientRecord patientRecord) {
        return CompletableFuture.supplyAsync(() -> convertToFHIRFormat(patientRecord));
    }

    /**
     * Convert PatientRecord to HL7 format asynchronously
     */
    public CompletableFuture<String> convertToHL7FormatAsync(PatientRecord patientRecord) {
        return CompletableFuture.supplyAsync(() -> convertToHL7Format(patientRecord));
    }
}
