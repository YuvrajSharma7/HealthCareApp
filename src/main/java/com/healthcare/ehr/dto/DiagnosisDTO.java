package com.healthcare.ehr.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Diagnosis
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisDTO {

    private String id;
    private String diagnosisCode;
    private String diagnosisName;
    private String description;
    private LocalDate diagnosisDate;
    private String diagnosedBy;
    private String clinicalFindings;
    private String treatmentPlan;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}

