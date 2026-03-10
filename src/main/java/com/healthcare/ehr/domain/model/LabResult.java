package com.healthcare.ehr.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * LabResult Entity - Represents laboratory test results for a patient
 */
@Entity
@Table(name = "lab_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String testName;

    @Column(nullable = false)
    private String result;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false)
    private String referenceRange;

    @Column(nullable = false)
    private LocalDate testDate;

    @Column(nullable = false)
    private String laboratory;

    @Column(nullable = false)
    private String orderedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(nullable = false)
    private LocalDateTime lastModifiedDate;

    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        lastModifiedDate = LocalDateTime.now();
        status = ResultStatus.COMPLETED;
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedDate = LocalDateTime.now();
    }

    public enum ResultStatus {
        PENDING, COMPLETED, REVIEWED, ABNORMAL
    }
}

