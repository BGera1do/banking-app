package com.banking_user_service.service;

import com.banking.common.exception.ResourceAlreadyExistsException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.model.Role;
import com.banking.common.security.SecurityUtils;
import com.banking.common.security.UserPrincipal;
import com.banking_user_service.client.AuthServiceClient;
import com.banking_user_service.dto.*;
import com.banking_user_service.entity.User;
import com.banking_user_service.repository.UserRepository;
import com.banking.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final AuthServiceClient authServiceClient;

    public UserResponse getCurrentUser() {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + principal.getUserId()));
        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse updateCurrentUser(UpdateUserRequest request) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + principal.getUserId()));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ResourceAlreadyExistsException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        User savedUser = userRepository.save(user);
        log.info("User updated: {}", savedUser.getUsername());
        return mapToUserResponse(savedUser);
    }

    // Admin methods for managing bankers
    @Transactional
    public UserResponse createBanker(CreateUserRequest request) {
        log.info("Creating banker with username: {}", request.getUsername());

        validateUniqueUser(request.getUsername(), request.getEmail());

        User banker = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .username(request.getUsername())
                .phone(request.getPhone())
                .role(Role.BANKER)
                .managedById(SecurityUtils.getCurrentUserId())
                .build();

        User savedBanker = userRepository.save(banker);

        // Register credentials in auth service
        RegisterCredentialRequest credentialRequest = RegisterCredentialRequest.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .email(request.getEmail())
                .role(Role.BANKER)
                .userId(savedBanker.getId())
                .build();

        ApiResponse<Void> response = authServiceClient.registerCredentials(credentialRequest);
        if (response == null || !response.isSuccess()) {
            log.error("Failed to register credentials for banker: {}", request.getUsername());
            userRepository.delete(savedBanker);
            String errorMessage = response != null ? response.getMessage() : "Failed to create banker credentials";
            if (errorMessage != null && errorMessage.contains("already exists")) {
                throw new ResourceAlreadyExistsException(errorMessage);
            }
            throw new RuntimeException(errorMessage);
        }

        log.info("Banker created successfully: {}", savedBanker.getUsername());
        return mapToUserResponse(savedBanker);
    }

    public List<UserResponse> getAllBankers() {
        return userRepository.findByRole(Role.BANKER).stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getBankerById(Long id) {
        User banker = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banker not found with id: " + id));

        if (banker.getRole() != Role.BANKER) {
            throw new ResourceNotFoundException("Banker not found with id: " + id);
        }

        return mapToUserResponse(banker);
    }

    @Transactional
    public UserResponse updateBanker(Long id, UpdateUserRequest request) {
        User banker = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banker not found with id: " + id));

        if (banker.getRole() != Role.BANKER) {
            throw new ResourceNotFoundException("Banker not found with id: " + id);
        }

        updateUserFields(banker, request);
        User savedBanker = userRepository.save(banker);
        log.info("Banker updated: {}", savedBanker.getUsername());
        return mapToUserResponse(savedBanker);
    }

    @Transactional
    public void deleteBanker(Long id) {
        User banker = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banker not found with id: " + id));

        if (banker.getRole() != Role.BANKER) {
            throw new ResourceNotFoundException("Banker not found with id: " + id);
        }

        // Delete credentials from auth service (this also revokes all tokens)
        ApiResponse<Void> response = authServiceClient.deleteCredentials(id);
        if (response == null || !response.isSuccess()) {
            log.warn("Failed to delete credentials for banker: {} - {}", banker.getUsername(), 
                    response != null ? response.getMessage() : "No response");
        }

        userRepository.delete(banker);
        log.info("Banker deleted: {}", banker.getUsername());
    }

    // Banker methods for managing clients
    @Transactional
    public UserResponse createClient(CreateUserRequest request) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Creating client with username: {} by banker: {}", request.getUsername(), principal.getUsername());

        validateUniqueUser(request.getUsername(), request.getEmail());

        User client = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .username(request.getUsername())
                .phone(request.getPhone())
                .role(Role.CLIENT)
                .managedById(principal.getUserId())
                .build();

        User savedClient = userRepository.save(client);

        // Register credentials in auth service
        RegisterCredentialRequest credentialRequest = RegisterCredentialRequest.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .email(request.getEmail())
                .role(Role.CLIENT)
                .userId(savedClient.getId())
                .build();

        ApiResponse<Void> response = authServiceClient.registerCredentials(credentialRequest);
        if (response == null || !response.isSuccess()) {
            log.error("Failed to register credentials for client: {}", request.getUsername());
            userRepository.delete(savedClient);
            String errorMessage = response != null ? response.getMessage() : "Failed to create client credentials";
            if (errorMessage != null && errorMessage.contains("already exists")) {
                throw new ResourceAlreadyExistsException(errorMessage);
            }
            throw new RuntimeException(errorMessage);
        }

        log.info("Client created successfully: {}", savedClient.getUsername());
        return mapToUserResponse(savedClient);
    }

    public List<UserResponse> getClientsByBanker() {
        Long bankerId = SecurityUtils.getCurrentUserId();
        return userRepository.findByRoleAndManagedById(Role.CLIENT, bankerId).stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getClientById(Long id) {
        Long bankerId = SecurityUtils.getCurrentUserId();
        User client = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (client.getRole() != Role.CLIENT) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }

        // Banker can only see their own clients
        if (!client.getManagedById().equals(bankerId)) {
            throw new UnauthorizedException("You are not authorized to view this client");
        }

        return mapToUserResponse(client);
    }

    @Transactional
    public UserResponse updateClient(Long id, UpdateUserRequest request) {
        Long bankerId = SecurityUtils.getCurrentUserId();
        User client = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (client.getRole() != Role.CLIENT) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }

        if (!client.getManagedById().equals(bankerId)) {
            throw new UnauthorizedException("You are not authorized to update this client");
        }

        updateUserFields(client, request);
        User savedClient = userRepository.save(client);
        log.info("Client updated: {}", savedClient.getUsername());
        return mapToUserResponse(savedClient);
    }

    @Transactional
    public void deleteClient(Long id) {
        Long bankerId = SecurityUtils.getCurrentUserId();
        User client = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (client.getRole() != Role.CLIENT) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }

        if (!client.getManagedById().equals(bankerId)) {
            throw new UnauthorizedException("You are not authorized to delete this client");
        }

        // Delete credentials from auth service (this also revokes all tokens)
        ApiResponse<Void> response = authServiceClient.deleteCredentials(id);
        if (response == null || !response.isSuccess()) {
            log.warn("Failed to delete credentials for client: {} - {}", client.getUsername(), 
                    response != null ? response.getMessage() : "No response");
        }

        userRepository.delete(client);
        log.info("Client deleted: {}", client.getUsername());
    }

    // Internal endpoint for other services
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToUserResponse(user);
    }

    private void validateUniqueUser(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new ResourceAlreadyExistsException("Username already exists: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("Email already exists: " + email);
        }
    }

    private void updateUserFields(User user, UpdateUserRequest request) {
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ResourceAlreadyExistsException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .username(user.getUsername())
                .phone(user.getPhone())
                .role(user.getRole())
                .managedById(user.getManagedById())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
