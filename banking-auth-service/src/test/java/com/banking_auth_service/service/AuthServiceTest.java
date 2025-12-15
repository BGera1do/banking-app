package com.banking_auth_service.service;

import com.banking.common.exception.ResourceAlreadyExistsException;
import com.banking.common.model.Role;
import com.banking_auth_service.dto.*;
import com.banking_auth_service.entity.RefreshToken;
import com.banking_auth_service.entity.UserCredential;
import com.banking_auth_service.exception.TokenRefreshException;
import com.banking_auth_service.repository.RefreshTokenRepository;
import com.banking_auth_service.repository.UserCredentialRepository;
import com.banking_auth_service.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserCredentialRepository userCredentialRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private UserCredential testUser;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = UserCredential.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .email("test@example.com")
                .role(Role.CLIENT)
                .userId(100L)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void login_Success() {
            // Arrange
            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn(testUser);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);
            when(jwtTokenProvider.generateToken(any(), anyLong(), anyString())).thenReturn("test-jwt-token");
            when(jwtTokenProvider.getExpirationTime()).thenReturn(3600000L);
            when(userCredentialRepository.save(any(UserCredential.class))).thenReturn(testUser);

            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken("refresh-token");
            refreshToken.setUserCredential(testUser);
            refreshToken.setExpiryDate(Instant.now().plusSeconds(86400));
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

            // Act
            AuthResponse response = authService.login(loginRequest);

            // Assert
            assertNotNull(response);
            assertEquals("test-jwt-token", response.getAccessToken());
            assertEquals("testuser", response.getUsername());
            assertEquals("CLIENT", response.getRole());
            assertEquals(100L, response.getUserId());
            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(refreshTokenRepository).revokeAllByUserCredential(testUser);
        }

        @Test
        @DisplayName("Should throw exception for invalid credentials")
        void login_InvalidCredentials_ThrowsException() {
            // Arrange
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            // Act & Assert
            assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
        }
    }

    @Nested
    @DisplayName("Refresh Token Tests")
    class RefreshTokenTests {

        @Test
        @DisplayName("Should refresh token successfully")
        void refreshToken_Success() {
            // Arrange
            RefreshTokenRequest request = new RefreshTokenRequest();
            request.setRefreshToken("valid-refresh-token");

            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken("valid-refresh-token");
            refreshToken.setUserCredential(testUser);
            refreshToken.setExpiryDate(Instant.now().plusSeconds(86400));
            refreshToken.setRevoked(false);

            when(refreshTokenRepository.findByToken("valid-refresh-token")).thenReturn(Optional.of(refreshToken));
            when(jwtTokenProvider.generateToken(any(), anyLong(), anyString())).thenReturn("new-jwt-token");
            when(jwtTokenProvider.getExpirationTime()).thenReturn(3600000L);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            AuthResponse response = authService.refreshToken(request);

            // Assert
            assertNotNull(response);
            assertEquals("new-jwt-token", response.getAccessToken());
            assertEquals("testuser", response.getUsername());
        }

        @Test
        @DisplayName("Should throw exception when refresh token not found")
        void refreshToken_TokenNotFound_ThrowsException() {
            // Arrange
            RefreshTokenRequest request = new RefreshTokenRequest();
            request.setRefreshToken("invalid-token");

            when(refreshTokenRepository.findByToken("invalid-token")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(TokenRefreshException.class, () -> authService.refreshToken(request));
        }

        @Test
        @DisplayName("Should throw exception when refresh token is revoked")
        void refreshToken_TokenRevoked_ThrowsException() {
            // Arrange
            RefreshTokenRequest request = new RefreshTokenRequest();
            request.setRefreshToken("revoked-token");

            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken("revoked-token");
            refreshToken.setRevoked(true);

            when(refreshTokenRepository.findByToken("revoked-token")).thenReturn(Optional.of(refreshToken));

            // Act & Assert
            assertThrows(TokenRefreshException.class, () -> authService.refreshToken(request));
        }

        @Test
        @DisplayName("Should throw exception when refresh token is expired")
        void refreshToken_TokenExpired_ThrowsException() {
            // Arrange
            RefreshTokenRequest request = new RefreshTokenRequest();
            request.setRefreshToken("expired-token");

            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken("expired-token");
            refreshToken.setExpiryDate(Instant.now().minusSeconds(3600));
            refreshToken.setRevoked(false);

            when(refreshTokenRepository.findByToken("expired-token")).thenReturn(Optional.of(refreshToken));

            // Act & Assert
            assertThrows(TokenRefreshException.class, () -> authService.refreshToken(request));
        }
    }

    @Nested
    @DisplayName("Register Tests")
    class RegisterTests {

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

            when(userCredentialRepository.existsByUsername("newuser")).thenReturn(false);
            when(userCredentialRepository.existsByEmail("newuser@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userCredentialRepository.save(any(UserCredential.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act & Assert
            assertDoesNotThrow(() -> authService.register(request));
            verify(userCredentialRepository).save(any(UserCredential.class));
        }

        @Test
        @DisplayName("Should throw exception when username already exists")
        void register_UsernameExists_ThrowsException() {
            // Arrange
            RegisterRequest request = new RegisterRequest();
            request.setUsername("existinguser");
            request.setEmail("new@example.com");

            when(userCredentialRepository.existsByUsername("existinguser")).thenReturn(true);

            // Act & Assert
            assertThrows(ResourceAlreadyExistsException.class, () -> authService.register(request));
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void register_EmailExists_ThrowsException() {
            // Arrange
            RegisterRequest request = new RegisterRequest();
            request.setUsername("newuser");
            request.setEmail("existing@example.com");

            when(userCredentialRepository.existsByUsername("newuser")).thenReturn(false);
            when(userCredentialRepository.existsByEmail("existing@example.com")).thenReturn(true);

            // Act & Assert
            assertThrows(ResourceAlreadyExistsException.class, () -> authService.register(request));
        }
    }

    @Nested
    @DisplayName("Token Validation Tests")
    class TokenValidationTests {

        @Test
        @DisplayName("Should validate token successfully")
        void validateToken_Success() {
            // Arrange
            String token = "Bearer valid-token";
            when(jwtTokenProvider.validateToken("valid-token")).thenReturn(true);
            when(jwtTokenProvider.extractUsername("valid-token")).thenReturn("testuser");
            when(jwtTokenProvider.extractUserId("valid-token")).thenReturn(100L);
            when(jwtTokenProvider.extractRole("valid-token")).thenReturn("CLIENT");
            when(userCredentialRepository.findByUserId(100L)).thenReturn(Optional.of(testUser));

            // Act
            TokenValidationResponse response = authService.validateToken(token);

            // Assert
            assertTrue(response.isValid());
            assertEquals("testuser", response.getUsername());
            assertEquals(100L, response.getUserId());
            assertEquals("CLIENT", response.getRole());
        }

        @Test
        @DisplayName("Should return invalid for null token")
        void validateToken_NullToken_ReturnsInvalid() {
            // Act
            TokenValidationResponse response = authService.validateToken(null);

            // Assert
            assertFalse(response.isValid());
        }

        @Test
        @DisplayName("Should return invalid for empty token")
        void validateToken_EmptyToken_ReturnsInvalid() {
            // Act
            TokenValidationResponse response = authService.validateToken("");

            // Assert
            assertFalse(response.isValid());
        }

        @Test
        @DisplayName("Should return invalid for invalid token")
        void validateToken_InvalidToken_ReturnsInvalid() {
            // Arrange
            when(jwtTokenProvider.validateToken("invalid-token")).thenReturn(false);

            // Act
            TokenValidationResponse response = authService.validateToken("Bearer invalid-token");

            // Assert
            assertFalse(response.isValid());
        }
    }
}
