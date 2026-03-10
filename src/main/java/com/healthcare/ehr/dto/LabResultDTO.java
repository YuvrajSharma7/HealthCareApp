package com.healthcare.ehr.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for LabResult
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabResultDTO {

    private String id;
    private String testName;
    private String result;
    private String unit;
    private String referenceRange;
    private LocalDate testDate;
    private String laboratory;
    private String orderedBy;
    private String notes;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}

