package com.healthcare.ehr.controller;

import com.healthcare.ehr.domain.model.PatientRecord;
import com.healthcare.ehr.dto.PatientRecordDTO;
import com.healthcare.ehr.dto.ResponseDTO;
import com.healthcare.ehr.service.AccessControlService;
import com.healthcare.ehr.service.PatientRecordManager;
import com.healthcare.ehr.security.JwtTokenProvider;
import com.healthcare.ehr.repository.UserRepository;
import com.healthcare.ehr.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * PatientRecordController Unit Tests
 * Tests REST API endpoints for patient record management
 */
@WebMvcTest(PatientRecordController.class)
class PatientRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientRecordManager patientRecordManager;

    @MockBean
    private AccessControlService accessControlService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private ModelMapper modelMapper;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private PatientRecord testPatientRecord;
    private PatientRecordDTO testPatientRecordDTO;

    @BeforeEach
    void setUp() {
        testPatientRecord = new PatientRecord();
        testPatientRecord.setId("record-1");
        testPatientRecord.setPatientId("P12345");
        testPatientRecord.setFirstName("John");
        testPatientRecord.setLastName("Doe");
        testPatientRecord.setEmail("john@example.com");

        testPatientRecordDTO = new PatientRecordDTO();
        testPatientRecordDTO.setId("record-1");
        testPatientRecordDTO.setPatientId("P12345");
        testPatientRecordDTO.setFirstName("John");
        testPatientRecordDTO.setLastName("Doe");
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetPatientRecordSuccess() throws Exception {
        // Arrange
        when(patientRecordManager.getPatientRecordById(
                anyString(), anyString(), anyString(), anyString()
        )).thenReturn(Optional.of(testPatientRecord));

        when(modelMapper.map(testPatientRecord, PatientRecordDTO.class))
                .thenReturn(testPatientRecordDTO);

        // Act & Assert
        mockMvc.perform(get("/patients/P12345")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetPatientRecordNotFound() throws Exception {
        // Arrange
        when(patientRecordManager.getPatientRecordById(
                anyString(), anyString(), anyString(), anyString()
        )).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/patients/P99999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testCreatePatientRecordSuccess() throws Exception {
        // Arrange
        when(patientRecordManager.createPatientRecord(
                any(PatientRecord.class), anyString(), anyString(), anyString()
        )).thenReturn(testPatientRecord);

        when(modelMapper.map(testPatientRecord, PatientRecordDTO.class))
                .thenReturn(testPatientRecordDTO);

        // Act & Assert
        mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":\"P12345\",\"firstName\":\"Jane\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testUpdatePatientRecordSuccess() throws Exception {
        // Arrange
        when(patientRecordManager.updatePatientRecord(
                anyString(), any(PatientRecord.class), anyString(), anyString(), anyString()
        )).thenReturn(testPatientRecord);

        when(modelMapper.map(testPatientRecord, PatientRecordDTO.class))
                .thenReturn(testPatientRecordDTO);

        // Act & Assert
        mockMvc.perform(put("/patients/record-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"record-1\",\"firstName\":\"John\",\"lastName\":\"Updated\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testDeletePatientRecordSuccess() throws Exception {
        // Arrange
        doNothing().when(patientRecordManager).deletePatientRecord(
                anyString(), anyString(), anyString(), anyString()
        );

        // Act & Assert
        mockMvc.perform(delete("/patients/record-1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testGetPatientRecordUnauthorized() throws Exception {
        // Act & Assert - No @WithMockUser annotation means no authentication
        mockMvc.perform(get("/patients/P12345")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}

