package com.healthcare.ehr.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Medication
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicationDTO {

    private String id;
    private String medicationName;
    private String dosage;
    private String frequency;
    private LocalDate prescribedDate;
    private LocalDate endDate;
    private String prescribedBy;
    private String indication;
    private String sideEffects;
    private String notes;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}

