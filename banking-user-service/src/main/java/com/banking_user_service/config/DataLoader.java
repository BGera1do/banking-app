package com.banking_user_service.config;

import com.banking.common.model.Role;
import com.banking_user_service.client.AuthServiceClient;
import com.banking_user_service.dto.RegisterCredentialRequest;
import com.banking_user_service.entity.User;
import com.banking_user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Disabled - using seeds.sql instead for comprehensive test data
// @Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthServiceClient authServiceClient;

    @Override
    public void run(String... args) {
        // Disabled - use seeds.sql for complete test data with accounts, cards, and transactions
        // createAdminIfNotExists();
        // createTestBankerIfNotExists();
        // createTestClientIfNotExists();
    }

    private void createAdminIfNotExists() {
        if (userRepository.existsByUsername("admin")) {
            log.info("Admin user already exists, skipping creation");
            return;
        }

        try {
            // Create admin user in user service
            User admin = User.builder()
                    .firstName("System")
                    .lastName("Admin")
                    .email("admin@bank.com")
                    .username("admin")
                    .phone("+1234567890")
                    .role(Role.ADMIN)
                    .build();

            User savedAdmin = userRepository.save(admin);
            log.info("Created admin user with ID: {}", savedAdmin.getId());

            // Register credentials in auth service
            RegisterCredentialRequest credentialRequest = RegisterCredentialRequest.builder()
                    .username("admin")
                    .password("admin123")
                    .email("admin@bank.com")
                    .role(Role.ADMIN)
                    .userId(savedAdmin.getId())
                    .build();

            authServiceClient.registerCredentials(credentialRequest);
            log.info("Registered admin credentials in auth service");

        } catch (Exception e) {
            log.error("Failed to create admin user: {}", e.getMessage());
        }
    }

    private void createTestBankerIfNotExists() {
        if (userRepository.existsByUsername("banker1")) {
            log.info("Test banker already exists, skipping creation");
            return;
        }

        try {
            // Create banker user in user service
            User banker = User.builder()
                    .firstName("John")
                    .lastName("Banker")
                    .email("banker1@bank.com")
                    .username("banker1")
                    .phone("+1234567891")
                    .role(Role.BANKER)
                    .build();

            User savedBanker = userRepository.save(banker);
            log.info("Created test banker with ID: {}", savedBanker.getId());

            // Register credentials in auth service
            RegisterCredentialRequest credentialRequest = RegisterCredentialRequest.builder()
                    .username("banker1")
                    .password("banker123")
                    .email("banker1@bank.com")
                    .role(Role.BANKER)
                    .userId(savedBanker.getId())
                    .build();

            authServiceClient.registerCredentials(credentialRequest);
            log.info("Registered banker credentials in auth service");

        } catch (Exception e) {
            log.error("Failed to create test banker: {}", e.getMessage());
        }
    }

    private void createTestClientIfNotExists() {
        if (userRepository.existsByUsername("client1")) {
            log.info("Test client already exists, skipping creation");
            return;
        }

        // Find banker to associate with client
        User banker = userRepository.findByUsername("banker1").orElse(null);
        if (banker == null) {
            log.warn("No banker found to associate with test client");
            return;
        }

        try {
            // Create client user in user service
            User client = User.builder()
                    .firstName("Jane")
                    .lastName("Client")
                    .email("client1@email.com")
                    .username("client1")
                    .phone("+1234567892")
                    .role(Role.CLIENT)
                    .managedById(banker.getId())
                    .build();

            User savedClient = userRepository.save(client);
            log.info("Created test client with ID: {}", savedClient.getId());

            // Register credentials in auth service
            RegisterCredentialRequest credentialRequest = RegisterCredentialRequest.builder()
                    .username("client1")
                    .password("client123")
                    .email("client1@email.com")
                    .role(Role.CLIENT)
                    .userId(savedClient.getId())
                    .build();

            authServiceClient.registerCredentials(credentialRequest);
            log.info("Registered client credentials in auth service");

        } catch (Exception e) {
            log.error("Failed to create test client: {}", e.getMessage());
        }
    }
}
