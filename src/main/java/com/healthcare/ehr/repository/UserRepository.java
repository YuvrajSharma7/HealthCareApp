package com.healthcare.ehr.repository;

import com.healthcare.ehr.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findByRole(User.UserRole role);

    List<User> findByStatus(User.UserStatus status);

    List<User> findByOrganization(String organization);

    @Query("SELECT u FROM User u WHERE u.specialty = :specialty AND u.status = :status")
    List<User> findBySpecialtyAndStatus(
            @Param("specialty") String specialty,
            @Param("status") User.UserStatus status);

    @Query("SELECT u FROM User u WHERE u.organization = :organization AND u.role = :role")
    List<User> findByOrganizationAndRole(
            @Param("organization") String organization,
            @Param("role") User.UserRole role);

    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    long countByStatus(@Param("status") User.UserStatus status);
}

