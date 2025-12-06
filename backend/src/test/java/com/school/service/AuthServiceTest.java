package com.school.service;

import com.school.dto.LoginRequestDto;
import com.school.dto.LoginResponseDto;
import com.school.dto.RegisterRequestDto;
import com.school.entity.Admin;
import com.school.exception.ConflictException;
import com.school.exception.TooManyRequestsException;
import com.school.exception.UnauthorizedException;
import com.school.repository.AdminRepository;
import com.school.security.JwtUtil;
import com.school.security.RateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Authentication Service Tests")
class AuthServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RateLimiter rateLimiter;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private LoginRequestDto loginRequest;
    private RegisterRequestDto registerRequest;
    private Admin admin;

    @BeforeEach
    void setUp() {
        loginRequest = LoginRequestDto.builder()
                .email("admin@school.com")
                .password("password123")
                .build();

        registerRequest = RegisterRequestDto.builder()
                .username("newadmin")
                .password("password123")
                .build();

        admin = Admin.builder()
                .id(1L)
                .username("admin")
                .password("encodedPassword")
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .enabled(true)
                .build();
    }

    @Test
    @DisplayName("Should successfully login with valid credentials")
    void testLogin_Success() {
        // Arrange
        String identifier = "admin_192.168.1.1";
        String token = "jwt.token.here";
        Long expiresIn = 86400000L;

        when(rateLimiter.tryConsume(identifier)).thenReturn(true);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(adminRepository.findByEmail(loginRequest.getEmail())).thenReturn(java.util.Optional.of(admin));
        when(jwtUtil.generateToken(admin.getUsername())).thenReturn(token);
        when(jwtUtil.getExpirationTime()).thenReturn(expiresIn);

        // Act
        LoginResponseDto response = authService.login(loginRequest, identifier);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo(token);
        assertThat(response.getType()).isEqualTo("Bearer");
        assertThat(response.getUsername()).isEqualTo(admin.getUsername());
        assertThat(response.getExpiresIn()).isEqualTo(expiresIn);

        verify(rateLimiter, times(1)).tryConsume(identifier);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(adminRepository, times(1)).findByEmail(loginRequest.getEmail());
        verify(jwtUtil, times(1)).generateToken(admin.getUsername());
    }

    @Test
    @DisplayName("Should throw UnauthorizedException with invalid credentials")
    void testLogin_InvalidCredentials() {
        // Arrange
        String identifier = "admin_192.168.1.1";

        when(rateLimiter.tryConsume(identifier)).thenReturn(true);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest, identifier))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid username or password");

        verify(rateLimiter, times(1)).tryConsume(identifier);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    @DisplayName("Should throw TooManyRequestsException when rate limit exceeded")
    void testLogin_RateLimitExceeded() {
        // Arrange
        String identifier = "admin_192.168.1.1";
        when(rateLimiter.tryConsume(identifier)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest, identifier))
                .isInstanceOf(TooManyRequestsException.class)
                .hasMessage("Too many login attempts. Please try again later.");

        verify(rateLimiter, times(1)).tryConsume(identifier);
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    @DisplayName("Should successfully register new admin")
    void testRegister_Success() {
        // Arrange
        when(adminRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(adminRepository.save(any(Admin.class))).thenReturn(admin);

        // Act
        authService.register(registerRequest);

        // Assert
        verify(adminRepository, times(1)).existsByUsername(registerRequest.getUsername());
        verify(passwordEncoder, times(1)).encode(registerRequest.getPassword());
        verify(adminRepository, times(1)).save(any(Admin.class));
    }

    @Test
    @DisplayName("Should throw ConflictException when username already exists")
    void testRegister_UsernameExists() {
        // Arrange
        when(adminRepository.existsByUsername(registerRequest.getUsername())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Username already exists");

        verify(adminRepository, times(1)).existsByUsername(registerRequest.getUsername());
        verify(passwordEncoder, never()).encode(anyString());
        verify(adminRepository, never()).save(any(Admin.class));
    }

    @Test
    @DisplayName("Should hash password before saving")
    void testRegister_PasswordHashing() {
        // Arrange
        String rawPassword = "password123";
        String encodedPassword = "$2a$10$encodedPasswordHash";

        when(adminRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> {
            Admin savedAdmin = invocation.getArgument(0);
            assertThat(savedAdmin.getPassword()).isEqualTo(encodedPassword);
            assertThat(savedAdmin.getPassword()).isNotEqualTo(rawPassword);
            return savedAdmin;
        });

        // Act
        authService.register(registerRequest);

        // Assert
        verify(passwordEncoder, times(1)).encode(rawPassword);
    }
}
