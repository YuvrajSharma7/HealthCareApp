package com.healthcare.ehr.controller;

import com.healthcare.ehr.domain.model.User;
import com.healthcare.ehr.dto.ResponseDTO;
import com.healthcare.ehr.repository.UserRepository;
import com.healthcare.ehr.security.JwtTokenProvider;
import com.healthcare.ehr.service.AccessControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * AuthenticationController - Handles user authentication and authorization
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AccessControlService accessControlService;
    private final UserRepository userRepository;

    /**
     * POST /auth/login - User login endpoint
     */
    @PostMapping("/login")
    public ResponseEntity<ResponseDTO<Map<String, String>>> login(
            @RequestBody LoginRequest loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtTokenProvider.generateToken(authentication);

            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Update last login
            accessControlService.updateLastLogin(user.getId());

            Map<String, String> response = new HashMap<>();
            response.put("token", jwt);
            response.put("type", "Bearer");
            response.put("username", user.getUsername());
            response.put("role", user.getRole().name());
            response.put("organization", user.getOrganization());

            log.info("User logged in successfully: {}", loginRequest.getUsername());
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Login successful", response));
        } catch (Exception e) {
            log.error("Login failed for user: {}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ResponseDTO.error(HttpStatus.UNAUTHORIZED.value(),
                            "Authentication Failed", "Invalid username or password"));
        }
    }

    /**
     * POST /auth/register - Register new healthcare provider
     */
    @PostMapping("/register")
    public ResponseEntity<ResponseDTO<Map<String, String>>> register(
            @RequestBody User user) {
        log.info("Registration request for user: {}", user.getUsername());

        try {
            User registeredUser = accessControlService.registerHealthcareProvider(user);

            Map<String, String> response = new HashMap<>();
            response.put("userId", registeredUser.getId());
            response.put("username", registeredUser.getUsername());
            response.put("email", registeredUser.getEmail());
            response.put("role", registeredUser.getRole().name());
            response.put("organization", registeredUser.getOrganization());

            log.info("User registered successfully: {}", user.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseDTO.success(HttpStatus.CREATED.value(),
                            "User registered successfully", response));
        } catch (Exception e) {
            log.error("Registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseDTO.error(HttpStatus.BAD_REQUEST.value(),
                            "Registration Failed", e.getMessage()));
        }
    }

    /**
     * POST /auth/logout - User logout endpoint
     */
    @PostMapping("/logout")
    public ResponseEntity<ResponseDTO<String>> logout() {
        log.info("User logout request");

        try {
            SecurityContextHolder.clearContext();
            return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                    "Logout successful", "User logged out"));
        } catch (Exception e) {
            log.error("Logout failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Logout Failed", e.getMessage()));
        }
    }

    /**
     * GET /auth/verify-token - Verify JWT token validity
     */
    @GetMapping("/verify-token")
    public ResponseEntity<ResponseDTO<Map<String, Boolean>>> verifyToken(
            @RequestHeader("Authorization") String token) {
        log.info("Token verification request");

        try {
            if (token != null && token.startsWith("Bearer ")) {
                String jwt = token.substring(7);
                boolean isValid = jwtTokenProvider.validateToken(jwt);

                Map<String, Boolean> response = new HashMap<>();
                response.put("valid", isValid);

                if (isValid) {
                    return ResponseEntity.ok(ResponseDTO.success(HttpStatus.OK.value(),
                            "Token is valid", response));
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(ResponseDTO.error(HttpStatus.UNAUTHORIZED.value(),
                                    "Invalid Token", "The provided token is invalid or expired"));
                }
            }

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseDTO.error(HttpStatus.BAD_REQUEST.value(),
                            "Bad Request", "Authorization header not found or invalid format"));
        } catch (Exception e) {
            log.error("Token verification failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error", e.getMessage()));
        }
    }

    /**
     * Login Request DTO
     */
    @lombok.Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}

