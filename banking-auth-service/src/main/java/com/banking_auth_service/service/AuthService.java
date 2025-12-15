package com.banking_auth_service.service;

import com.banking.common.exception.ResourceAlreadyExistsException;
import com.banking_auth_service.dto.*;
import com.banking_auth_service.entity.RefreshToken;
import com.banking_auth_service.entity.UserCredential;
import com.banking_auth_service.exception.AuthException;
import com.banking_auth_service.exception.TokenRefreshException;
import com.banking_auth_service.repository.RefreshTokenRepository;
import com.banking_auth_service.repository.UserCredentialRepository;
import com.banking_auth_service.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserCredentialRepository userCredentialRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.refresh-expiration}")
    private long refreshTokenExpiration;

    @Transactional
    public AuthResponse login(LoginRequest loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getUsername());
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        UserCredential user = (UserCredential) authentication.getPrincipal();
        
        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userCredentialRepository.save(user);

        // Revoke old refresh tokens
        refreshTokenRepository.revokeAllByUserCredential(user);

        String accessToken = jwtTokenProvider.generateToken(user, user.getUserId(), user.getRole().name());
        RefreshToken refreshToken = createRefreshToken(user);

        log.info("Login successful for user: {}", loginRequest.getUsername());
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationTime())
                .username(user.getUsername())
                .role(user.getRole().name())
                .userId(user.getUserId())
                .build();
    }

    @Transactional
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserCredential user) {
            refreshTokenRepository.revokeAllByUserCredential(user);
            log.info("Logout successful for user: {}", user.getUsername());
        }
        SecurityContextHolder.clearContext();
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        
        RefreshToken refreshToken = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new TokenRefreshException("Refresh token not found"));

        if (refreshToken.isRevoked()) {
            throw new TokenRefreshException("Refresh token was revoked");
        }

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new TokenRefreshException("Refresh token was expired. Please make a new login request");
        }

        UserCredential user = refreshToken.getUserCredential();
        String accessToken = jwtTokenProvider.generateToken(user, user.getUserId(), user.getRole().name());

        // Revoke old and create new refresh token
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        RefreshToken newRefreshToken = createRefreshToken(user);

        log.info("Token refreshed for user: {}", user.getUsername());
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationTime())
                .username(user.getUsername())
                .role(user.getRole().name())
                .userId(user.getUserId())
                .build();
    }

    @Transactional
    public void register(RegisterRequest request) {
        log.info("Registration attempt for username: {}", request.getUsername());
        
        if (userCredentialRepository.existsByUsername(request.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists: " + request.getUsername());
        }

        if (userCredentialRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists: " + request.getEmail());
        }

        UserCredential userCredential = UserCredential.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(request.getRole())
                .userId(request.getUserId())
                .enabled(true)
                .accountNonLocked(true)
                .build();

        userCredentialRepository.save(userCredential);
        log.info("Registration successful for username: {}", request.getUsername());
    }

    public TokenValidationResponse validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return TokenValidationResponse.builder()
                    .valid(false)
                    .build();
        }

        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!jwtTokenProvider.validateToken(token)) {
            return TokenValidationResponse.builder()
                    .valid(false)
                    .build();
        }

        String username = jwtTokenProvider.extractUsername(token);
        Long userId = jwtTokenProvider.extractUserId(token);
        String role = jwtTokenProvider.extractRole(token);

        // Check if user still exists (may have been deleted)
        if (!userExistsByUserId(userId)) {
            log.warn("Token validation failed: user no longer exists for userId: {}", userId);
            return TokenValidationResponse.builder()
                    .valid(false)
                    .build();
        }

        return TokenValidationResponse.builder()
                .valid(true)
                .username(username)
                .userId(userId)
                .role(role)
                .build();
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserCredential user)) {
            throw new AuthException("User not authenticated");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new AuthException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userCredentialRepository.save(user);
        
        // Revoke all refresh tokens after password change
        refreshTokenRepository.revokeAllByUserCredential(user);
        
        log.info("Password changed for user: {}", user.getUsername());
    }

    private RefreshToken createRefreshToken(UserCredential user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .userCredential(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public void deleteCredentialsByUserId(Long userId) {
        log.info("Deleting credentials for userId: {}", userId);
        
        UserCredential userCredential = userCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new com.banking.common.exception.ResourceNotFoundException("User credentials not found for userId: " + userId));
        
        // Revoke and delete all refresh tokens for this user
        refreshTokenRepository.deleteAllByUserCredential(userCredential);
        
        // Delete the user credentials
        userCredentialRepository.delete(userCredential);
        
        log.info("Credentials deleted for userId: {}", userId);
    }

    public boolean userExistsByUserId(Long userId) {
        return userCredentialRepository.findByUserId(userId).isPresent();
    }
}
