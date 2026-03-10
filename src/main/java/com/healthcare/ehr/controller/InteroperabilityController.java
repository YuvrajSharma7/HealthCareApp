package com.healthcare.ehr.controller;

import com.healthcare.ehr.domain.model.User;
import com.healthcare.ehr.dto.ResponseDTO;
import com.healthcare.ehr.service.InteroperabilityHandler;
import com.healthcare.ehr.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * InteroperabilityController - Handles data export and sharing with healthcare providers
 */
@Slf4j
@RestController
@RequestMapping("/interoperability")
@RequiredArgsConstructor
public class InteroperabilityController {

    private final InteroperabilityHandler interoperabilityHandler;
    private final UserRepository userRepository;

    /**
     * GET /interoperability/export/{recordId}?format=FHIR - Export patient record in FHIR format
     */
    @GetMapping("/export/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'HEALTHCARE_PROVIDER', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<String>> exportPatientRecord(
            @PathVariable String recordId,
            @RequestParam(defaultValue = "FHIR") String format) {
        log.info("Exporting patient record {} in {} format", recordId, format);

        try {
            String userId = getCurrentUserId();
            User user = getCurrentUser();

            String exportedData = interoperabilityHandler.exportPatientRecord(
                    recordId, format, userId, user.getUsername(), user.getRole().name());

            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Patient record exported successfully in " + format + " format", exportedData));
        } catch (Exception e) {
            log.error("Error exporting patient record: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Export Failed", e.getMessage()));
        }
    }

    /**
     * POST /interoperability/share/{recordId} - Share patient record with healthcare provider
     */
    @PostMapping("/share/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'HEALTHCARE_PROVIDER', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<String>> sharePatientRecord(
            @PathVariable String recordId,
            @RequestBody ShareRequest shareRequest) {
        log.info("Sharing patient record {} with provider: {}", recordId, shareRequest.getProviderName());

        try {
            String userId = getCurrentUserId();
            User user = getCurrentUser();

            interoperabilityHandler.sharePatientRecord(
                    recordId,
                    shareRequest.getProviderId(),
                    shareRequest.getProviderName(),
                    userId,
                    user.getUsername(),
                    user.getRole().name()
            );

            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Patient record shared successfully with provider: " + shareRequest.getProviderName(),
                    "Shared with: " + shareRequest.getProviderName()));
        } catch (Exception e) {
            log.error("Error sharing patient record: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Share Failed", e.getMessage()));
        }
    }

    /**
     * GET /interoperability/diagnoses/{recordId} - Get diagnoses in standard format
     */
    @GetMapping("/diagnoses/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'HEALTHCARE_PROVIDER', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<Object>> getDiagnosesInStandardFormat(
            @PathVariable String recordId) {
        log.info("Retrieving diagnoses for record: {}", recordId);

        try {
            var diagnoses = interoperabilityHandler.getDiagnosesInStandardFormat(recordId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Diagnoses retrieved in standard format", diagnoses));
        } catch (Exception e) {
            log.error("Error retrieving diagnoses: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /interoperability/medications/{recordId} - Get medications in standard format
     */
    @GetMapping("/medications/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PHARMACIST', 'NURSE', 'HEALTHCARE_PROVIDER', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<Object>> getMedicationsInStandardFormat(
            @PathVariable String recordId) {
        log.info("Retrieving medications for record: {}", recordId);

        try {
            var medications = interoperabilityHandler.getMedicationsInStandardFormat(recordId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Medications retrieved in standard format", medications));
        } catch (Exception e) {
            log.error("Error retrieving medications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /interoperability/treatments/{recordId} - Get treatments in standard format
     */
    @GetMapping("/treatments/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'HEALTHCARE_PROVIDER', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<Object>> getTreatmentsInStandardFormat(
            @PathVariable String recordId) {
        log.info("Retrieving treatments for record: {}", recordId);

        try {
            var treatments = interoperabilityHandler.getTreatmentsInStandardFormat(recordId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Treatments retrieved in standard format", treatments));
        } catch (Exception e) {
            log.error("Error retrieving treatments: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /interoperability/lab-results/{recordId} - Get lab results in standard format
     */
    @GetMapping("/lab-results/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'LAB_TECHNICIAN', 'NURSE', 'HEALTHCARE_PROVIDER', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<Object>> getLabResultsInStandardFormat(
            @PathVariable String recordId) {
        log.info("Retrieving lab results for record: {}", recordId);

        try {
            var labResults = interoperabilityHandler.getLabResultsInStandardFormat(recordId);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Lab results retrieved in standard format", labResults));
        } catch (Exception e) {
            log.error("Error retrieving lab results: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * Helper method to get current user ID
     */
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    /**
     * Helper method to get current user
     */
    private User getCurrentUser() {
        String username = getCurrentUserId();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    /**
     * Share Request DTO
     */
    @lombok.Data
    public static class ShareRequest {
        private String providerId;
        private String providerName;
    }
}

