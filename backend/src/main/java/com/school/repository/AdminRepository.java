package com.school.repository;

import com.school.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Admin entity
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Find admin by username
     */
    Optional<Admin> findByUsername(String username);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find admin by email
     */
    Optional<Admin> findByEmail(String email);

    /**
     * Find admin by reset token
     */
    Optional<Admin> findByResetToken(String resetToken);
}
