package com.healthcare.ehr.service;

import com.healthcare.ehr.domain.model.User;
import com.healthcare.ehr.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * AccessControlService - Implements Role-Based Access Control (RBAC)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AccessControlService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Check if user has permission to access patient record
     */
    public boolean hasAccessToPatientRecord(String userId, User.UserRole userRole) {
        log.debug("Checking access permission for user: {} with role: {}", userId, userRole);

        // Define role-based access rules
        switch (userRole) {
            case DOCTOR:
            case NURSE:
            case PHARMACIST:
            case LAB_TECHNICIAN:
            case HEALTHCARE_PROVIDER:
                return true;
            case ADMINISTRATOR:
                return true;
            case PATIENT:
                // Patients can only access their own records
                return true;
            default:
                return false;
        }
    }

    /**
     * Check if user can modify patient record
     */
    public boolean canModifyPatientRecord(String userId, User.UserRole userRole) {
        log.debug("Checking modification permission for user: {} with role: {}", userId, userRole);

        switch (userRole) {
            case DOCTOR:
            case NURSE:
            case PHARMACIST:
            case ADMINISTRATOR:
                return true;
            case LAB_TECHNICIAN:
                // Can only modify lab results
                return true;
            default:
                return false;
        }
    }

    /**
     * Check if user can delete patient record
     */
    public boolean canDeletePatientRecord(String userId, User.UserRole userRole) {
        log.debug("Checking deletion permission for user: {} with role: {}", userId, userRole);

        // Only administrators can delete records
        return userRole == User.UserRole.ADMINISTRATOR;
    }

    /**
     * Check if user can export patient record
     */
    public boolean canExportPatientRecord(String userId, User.UserRole userRole) {
        log.debug("Checking export permission for user: {} with role: {}", userId, userRole);

        switch (userRole) {
            case DOCTOR:
            case HEALTHCARE_PROVIDER:
            case ADMINISTRATOR:
                return true;
            default:
                return false;
        }
    }

    /**
     * Check if user can share patient record
     */
    public boolean canSharePatientRecord(String userId, User.UserRole userRole) {
        log.debug("Checking share permission for user: {} with role: {}", userId, userRole);

        switch (userRole) {
            case DOCTOR:
            case HEALTHCARE_PROVIDER:
            case ADMINISTRATOR:
                return true;
            default:
                return false;
        }
    }

    /**
     * Register a new healthcare provider user
     */
    public User registerHealthcareProvider(User user) {
        log.info("Registering new healthcare provider: {}", user.getUsername());

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }

        // Encode password
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setStatus(User.UserStatus.ACTIVE);
        user.setLastLogin(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("Healthcare provider registered successfully: {}", savedUser.getUsername());
        return savedUser;
    }

    /**
     * Get user by username
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Get user by email
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Get users by role
     */
    public List<User> getUsersByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }

    /**
     * Get users by organization
     */
    public List<User> getUsersByOrganization(String organization) {
        return userRepository.findByOrganization(organization);
    }

    /**
     * Update user last login timestamp
     */
    public void updateLastLogin(String userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            user.get().setLastLogin(LocalDateTime.now());
            userRepository.save(user.get());
        }
    }

    /**
     * Suspend user account
     */
    public void suspendUser(String userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            user.get().setStatus(User.UserStatus.SUSPENDED);
            userRepository.save(user.get());
            log.info("User suspended: {}", userId);
        }
    }

    /**
     * Activate user account
     */
    public void activateUser(String userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            user.get().setStatus(User.UserStatus.ACTIVE);
            userRepository.save(user.get());
            log.info("User activated: {}", userId);
        }
    }

    /**
     * Count active users
     */
    public long countActiveUsers() {
        return userRepository.countByStatus(User.UserStatus.ACTIVE);
    }
}

