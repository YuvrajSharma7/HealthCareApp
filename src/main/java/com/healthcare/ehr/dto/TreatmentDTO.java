package com.healthcare.ehr.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Treatment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentDTO {

    private String id;
    private String treatmentType;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String providerId;
    private String providerName;
    private String notes;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}

