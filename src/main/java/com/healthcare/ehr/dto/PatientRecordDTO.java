package com.healthcare.ehr.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for PatientRecord
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientRecordDTO {

    private String id;
    private String patientId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String dateOfBirth;
    private String gender;
    private String bloodType;
    private String address;
    private String medicalHistory;
    private String allergies;
    private List<TreatmentDTO> treatments;
    private List<MedicationDTO> medications;
    private List<LabResultDTO> labResults;
    private List<DiagnosisDTO> diagnoses;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
    private String createdBy;
    private String lastModifiedBy;
}

