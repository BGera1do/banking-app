package com.banking_auth_service.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    private UserDetails userDetails;
    
    // Base64 encoded secret key (at least 256 bits)
    private static final String TEST_SECRET = "dGhpc2lzYXZlcnlsb25nc2VjcmV0a2V5Zm9yand0dG9rZW5nZW5lcmF0aW9uYW5kaXRzaG91bGRiZWF0bGVhc3QyNTZiaXRz";

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpiration", 3600000L); // 1 hour

        userDetails = new User("testuser", "password", Collections.emptyList());
    }

    @Test
    void generateToken_Success() {
        // Act
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "CLIENT");

        // Assert
        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void extractUsername_Success() {
        // Arrange
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "CLIENT");

        // Act
        String username = jwtTokenProvider.extractUsername(token);

        // Assert
        assertEquals("testuser", username);
    }

    @Test
    void extractUserId_Success() {
        // Arrange
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "CLIENT");

        // Act
        Long userId = jwtTokenProvider.extractUserId(token);

        // Assert
        assertEquals(100L, userId);
    }

    @Test
    void extractRole_Success() {
        // Arrange
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "BANKER");

        // Act
        String role = jwtTokenProvider.extractRole(token);

        // Assert
        assertEquals("BANKER", role);
    }

    @Test
    void validateToken_ValidToken_ReturnsTrue() {
        // Arrange
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "CLIENT");

        // Act
        boolean isValid = jwtTokenProvider.validateToken(token, userDetails);

        // Assert
        assertTrue(isValid);
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        // Arrange
        String invalidToken = "invalid.jwt.token";

        // Act
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void isTokenExpired_ValidToken_ReturnsFalse() {
        // Arrange
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "CLIENT");

        // Act
        boolean isExpired = jwtTokenProvider.isTokenExpired(token);

        // Assert
        assertFalse(isExpired);
    }

    @Test
    void extractExpiration_Success() {
        // Arrange
        String token = jwtTokenProvider.generateToken(userDetails, 100L, "CLIENT");

        // Act
        Date expiration = jwtTokenProvider.extractExpiration(token);

        // Assert
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void getExpirationTime_ReturnsConfiguredValue() {
        // Act
        long expirationTime = jwtTokenProvider.getExpirationTime();

        // Assert
        assertEquals(3600000L, expirationTime);
    }
}
