package com.banking_auth_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking.common.model.Role;
import com.banking_auth_service.dto.*;
import com.banking_auth_service.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private AuthResponse authResponse;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        authResponse = AuthResponse.builder()
                .accessToken("test-jwt-token")
                .refreshToken("test-refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600000L)
                .username("testuser")
                .role("CLIENT")
                .userId(100L)
                .build();

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    @Test
    @DisplayName("Should login successfully")
    void login_Success() {
        // Arrange
        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        // Act
        ResponseEntity<ApiResponse<AuthResponse>> response = authController.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("test-jwt-token", response.getBody().getData().getAccessToken());
        assertEquals("testuser", response.getBody().getData().getUsername());
    }

    @Test
    @DisplayName("Should logout successfully")
    void logout_Success() {
        // Arrange
        doNothing().when(authService).logout();

        // Act
        ResponseEntity<ApiResponse<Void>> response = authController.logout();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(authService).logout();
    }

    @Test
    @DisplayName("Should refresh token successfully")
    void refreshToken_Success() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("valid-refresh-token");

        when(authService.refreshToken(any(RefreshTokenRequest.class))).thenReturn(authResponse);

        // Act
        ResponseEntity<ApiResponse<AuthResponse>> response = authController.refreshToken(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("test-jwt-token", response.getBody().getData().getAccessToken());
    }

    @Test
    @DisplayName("Should register user successfully")
    void register_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setPassword("password123");
        request.setEmail("newuser@example.com");
        request.setRole(Role.CLIENT);
        request.setUserId(200L);

        doNothing().when(authService).register(any(RegisterRequest.class));

        // Act
        ResponseEntity<ApiResponse<Void>> response = authController.register(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should validate token successfully")
    void validateToken_Success() {
        // Arrange
        TokenValidationResponse validationResponse = TokenValidationResponse.builder()
                .valid(true)
                .username("testuser")
                .role("CLIENT")
                .userId(100L)
                .build();

        when(authService.validateToken(anyString())).thenReturn(validationResponse);

        // Act
        ResponseEntity<ApiResponse<TokenValidationResponse>> response = authController.validateToken("Bearer test-token");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertTrue(response.getBody().getData().isValid());
    }

    @Test
    @DisplayName("Should change password successfully")
    void changePassword_Success() {
        // Arrange
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword123");

        doNothing().when(authService).changePassword(any(ChangePasswordRequest.class));

        // Act
        ResponseEntity<ApiResponse<Void>> response = authController.changePassword(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(authService).changePassword(any(ChangePasswordRequest.class));
    }
}
