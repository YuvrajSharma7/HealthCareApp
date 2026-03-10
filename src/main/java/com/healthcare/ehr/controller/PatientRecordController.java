package com.healthcare.ehr.controller;

import com.healthcare.ehr.domain.model.PatientRecord;
import com.healthcare.ehr.dto.PatientRecordDTO;
import com.healthcare.ehr.dto.ResponseDTO;
import com.healthcare.ehr.service.AccessControlService;
import com.healthcare.ehr.service.PatientRecordManager;
import com.healthcare.ehr.security.JwtTokenProvider;
import com.healthcare.ehr.repository.UserRepository;
import com.healthcare.ehr.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * PatientRecordController - Handles patient record API endpoints
 */
@Slf4j
@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientRecordController {

    private final PatientRecordManager patientRecordManager;
    private final AccessControlService accessControlService;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    /**
     * GET /patients/{patientId} - Retrieve patient health records
     */
    @GetMapping("/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'PHARMACIST', 'ADMINISTRATOR', 'HEALTHCARE_PROVIDER')")
    public ResponseEntity<ResponseDTO<PatientRecordDTO>> getPatientRecord(@PathVariable String patientId) {
        log.info("Retrieving patient record for patient ID: {}", patientId);

        try {
            String userId = getCurrentUserId();
            User user = getCurrentUser();

            // Check access control
            if (!accessControlService.hasAccessToPatientRecord(userId, user.getRole())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseDTO.error(HttpStatus.FORBIDDEN.value(),
                                "Access Denied", "You don't have permission to access this record"));
            }

            Optional<PatientRecord> patientRecord = patientRecordManager
                    .getPatientRecordByPatientId(patientId, userId, user.getUsername(), user.getRole().name());

            if (patientRecord.isPresent()) {
                PatientRecordDTO dto = modelMapper.map(patientRecord.get(), PatientRecordDTO.class);
                return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                        "Patient record retrieved successfully", dto));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseDTO.error(HttpStatus.NOT_FOUND.value(),
                                "Patient Not Found", "No patient record found for ID: " + patientId));
            }
        } catch (Exception e) {
            log.error("Error retrieving patient record: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * POST /patients - Create a new patient record
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<PatientRecordDTO>> createPatientRecord(
            @RequestBody PatientRecord patientRecord) {
        log.info("Creating new patient record for patient: {}", patientRecord.getPatientId());

        try {
            String userId = getCurrentUserId();
            User user = getCurrentUser();

            PatientRecord createdRecord = patientRecordManager
                    .createPatientRecord(patientRecord, userId, user.getUsername(), user.getRole().name());

            PatientRecordDTO dto = modelMapper.map(createdRecord, PatientRecordDTO.class);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseDTO.success(HttpStatus.CREATED.value(),
                            "Patient record created successfully", dto));
        } catch (Exception e) {
            log.error("Error creating patient record: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * PUT /patients/{recordId} - Update patient record
     */
    @PutMapping("/{recordId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<PatientRecordDTO>> updatePatientRecord(
            @PathVariable String recordId,
            @RequestBody PatientRecord updatedRecord) {
        log.info("Updating patient record with ID: {}", recordId);

        try {
            String userId = getCurrentUserId();
            User user = getCurrentUser();

            // Check modification permission
            if (!accessControlService.canModifyPatientRecord(userId, user.getRole())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseDTO.error(HttpStatus.FORBIDDEN.value(),
                                "Access Denied", "You don't have permission to modify this record"));
            }

            PatientRecord modifiedRecord = patientRecordManager
                    .updatePatientRecord(recordId, updatedRecord, userId, user.getUsername(), user.getRole().name());

            PatientRecordDTO dto = modelMapper.map(modifiedRecord, PatientRecordDTO.class);
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Patient record updated successfully", dto));
        } catch (Exception e) {
            log.error("Error updating patient record: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * DELETE /patients/{recordId} - Delete patient record
     */
    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<String>> deletePatientRecord(@PathVariable String recordId) {
        log.info("Deleting patient record with ID: {}", recordId);

        try {
            String userId = getCurrentUserId();
            User user = getCurrentUser();

            // Check deletion permission
            if (!accessControlService.canDeletePatientRecord(userId, user.getRole())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ResponseDTO.error(HttpStatus.FORBIDDEN.value(),
                                "Access Denied", "Only administrators can delete records"));
            }

            patientRecordManager.deletePatientRecord(recordId, userId, user.getUsername(), user.getRole().name());
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Patient record deleted successfully", "Record ID: " + recordId));
        } catch (Exception e) {
            log.error("Error deleting patient record: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /patients/search?term=... - Search patient records
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'ADMINISTRATOR', 'HEALTHCARE_PROVIDER')")
    public ResponseEntity<ResponseDTO<List<PatientRecordDTO>>> searchPatients(
            @RequestParam String term) {
        log.info("Searching for patients with term: {}", term);

        try {
            List<PatientRecord> results = patientRecordManager.searchPatients(term);
            List<PatientRecordDTO> dtos = results.stream()
                    .map(record -> modelMapper.map(record, PatientRecordDTO.class))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Search completed successfully", dtos));
        } catch (Exception e) {
            log.error("Error searching patients: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * GET /patients/active/all - Get all active patient records
     */
    @GetMapping("/active/all")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR')")
    public ResponseEntity<ResponseDTO<List<PatientRecordDTO>>> getAllActivePatients() {
        log.info("Retrieving all active patient records");

        try {
            List<PatientRecord> records = patientRecordManager.getAllActivePatients();
            List<PatientRecordDTO> dtos = records.stream()
                    .map(record -> modelMapper.map(record, PatientRecordDTO.class))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Active patients retrieved successfully", dtos));
        } catch (Exception e) {
            log.error("Error retrieving active patients: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * Helper method to get current user ID from security context
     */
    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    /**
     * Helper method to get current user from database
     */
    private User getCurrentUser() {
        String username = getCurrentUserId();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
}

