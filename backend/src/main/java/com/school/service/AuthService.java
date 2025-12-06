package com.school.service;

import com.school.dto.*;
import com.school.entity.Admin;
import com.school.exception.*;
import com.school.repository.AdminRepository;
import com.school.security.JwtUtil;
import com.school.security.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

/**
 * Authentication service
 * Handles login and registration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final RateLimiter rateLimiter;
    private final EmailService emailService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    /**
     * Login admin user
     */
    @Transactional(readOnly = true)
    public LoginResponseDto login(LoginRequestDto request, String identifier) {
        log.info("Login attempt for email: {}", request.getEmail());

        // Check rate limit
        if (!rateLimiter.tryConsume(identifier)) {
            log.warn("Rate limit exceeded for identifier: {}", identifier);
            throw new TooManyRequestsException("Too many login attempts. Please try again later.");
        }

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Find admin by email to get username
            Admin admin = adminRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

            // Generate JWT token with username
            String token = jwtUtil.generateToken(admin.getUsername());

            log.info("Login successful for email: {}", request.getEmail());

            return LoginResponseDto.builder()
                    .token(token)
                    .type("Bearer")
                    .username(admin.getUsername())
                    .expiresIn(jwtUtil.getExpirationTime())
                    .build();

        } catch (AuthenticationException e) {
            log.error("Login failed for email: {}", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    /**
     * Register new admin user
     */
    @Transactional
    public void register(RegisterRequestDto request) {
        log.info("Registration attempt for email: {}", request.getEmail());

        // Check if email already exists
        if (adminRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new ConflictException("Email already exists");
        }

        // Create new admin
        Admin admin = Admin.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .enabled(true)
                .build();

        adminRepository.save(admin);
        log.info("Registration successful for email: {}", request.getEmail());
    }

    /**
     * Initiate forgot password process
     */
    @Transactional
    public void forgotPassword(ForgotPasswordRequestDto request) {
        log.info("Forgot password request for email: {}", request.getEmail());

        Admin admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("No account found with this email address"));

        // Generate reset token
        String resetToken = UUID.randomUUID().toString();
        
        // Set token expiry to 1 hour from now
        Date expiryDate = new Date(System.currentTimeMillis() + 3600000); // 1 hour
        
        admin.setResetToken(resetToken);
        admin.setResetTokenExpiry(expiryDate);
        adminRepository.save(admin);

        // Send reset email
        String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;
        emailService.sendPasswordResetEmail(admin.getEmail(), admin.getUsername(), resetToken, resetUrl);

        log.info("Password reset email sent for username: {}", admin.getUsername());
    }

    /**
     * Reset password using token
     */
    @Transactional
    public void resetPassword(ResetPasswordRequestDto request) {
        log.info("Password reset attempt with token");

        Admin admin = adminRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        // Check if token is expired
        if (admin.getResetTokenExpiry() == null || admin.getResetTokenExpiry().before(new Date())) {
            throw new BadRequestException("Reset token has expired");
        }

        // Update password
        admin.setPassword(passwordEncoder.encode(request.getNewPassword()));
        admin.setResetToken(null);
        admin.setResetTokenExpiry(null);
        adminRepository.save(admin);

        // Send confirmation email
        if (admin.getEmail() != null) {
            emailService.sendPasswordChangedEmail(admin.getEmail(), admin.getUsername());
        }

        log.info("Password reset successful for username: {}", admin.getUsername());
    }
}
