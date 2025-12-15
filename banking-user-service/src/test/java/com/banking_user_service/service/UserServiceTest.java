package com.banking_user_service.service;

import com.banking.common.exception.ResourceAlreadyExistsException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.model.Role;
import com.banking.common.security.UserPrincipal;
import com.banking_user_service.client.AuthServiceClient;
import com.banking.common.dto.ApiResponse;
import com.banking_user_service.dto.*;
import com.banking_user_service.entity.User;
import com.banking_user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthServiceClient authServiceClient;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private User testBanker;
    private User testClient;
    private UserPrincipal clientPrincipal;
    private UserPrincipal bankerPrincipal;
    private UserPrincipal adminPrincipal;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .username("johndoe")
                .phone("1234567890")
                .role(Role.CLIENT)
                .build();

        testBanker = User.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Banker")
                .email("jane@bank.com")
                .username("janebanker")
                .phone("0987654321")
                .role(Role.BANKER)
                .managedById(1L)
                .build();

        testClient = User.builder()
                .id(3L)
                .firstName("Bob")
                .lastName("Client")
                .email("bob@example.com")
                .username("bobclient")
                .phone("5555555555")
                .role(Role.CLIENT)
                .managedById(2L)
                .build();

        clientPrincipal = new UserPrincipal(1L, "johndoe", "CLIENT");
        bankerPrincipal = new UserPrincipal(2L, "janebanker", "BANKER");
        adminPrincipal = new UserPrincipal(1L, "admin", "ADMIN");
    }

    private void mockSecurityContext(UserPrincipal principal) {
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("Current User Tests")
    class CurrentUserTests {

        @Test
        @DisplayName("Should get current user successfully")
        void getCurrentUser_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

            // Act
            UserResponse response = userService.getCurrentUser();

            // Assert
            assertNotNull(response);
            assertEquals("johndoe", response.getUsername());
            assertEquals("john@example.com", response.getEmail());
            assertEquals(Role.CLIENT, response.getRole());
        }

        @Test
        @DisplayName("Should throw exception when current user not found")
        void getCurrentUser_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(userRepository.findById(1L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> userService.getCurrentUser());
        }

        @Test
        @DisplayName("Should update current user successfully")
        void updateCurrentUser_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            UpdateUserRequest request = new UpdateUserRequest();
            request.setFirstName("Johnny");
            request.setPhone("9999999999");

            // Act
            UserResponse response = userService.updateCurrentUser(request);

            // Assert
            assertNotNull(response);
            assertEquals("Johnny", response.getFirstName());
            assertEquals("9999999999", response.getPhone());
        }

        @Test
        @DisplayName("Should throw exception when updating email to existing one")
        void updateCurrentUser_EmailExists_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

            UpdateUserRequest request = new UpdateUserRequest();
            request.setEmail("existing@example.com");

            // Act & Assert
            assertThrows(ResourceAlreadyExistsException.class, () -> userService.updateCurrentUser(request));
        }
    }

    @Nested
    @DisplayName("Admin Banker Management Tests")
    class AdminBankerManagementTests {

        @Test
        @DisplayName("Should create banker successfully")
        void createBanker_Success() {
            // Arrange
            mockSecurityContext(adminPrincipal);

            when(userRepository.existsByUsername("newbanker")).thenReturn(false);
            when(userRepository.existsByEmail("newbanker@bank.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(10L);
                return user;
            });
            when(authServiceClient.registerCredentials(any())).thenReturn(ApiResponse.success(null));

            CreateUserRequest request = new CreateUserRequest();
            request.setFirstName("New");
            request.setLastName("Banker");
            request.setUsername("newbanker");
            request.setEmail("newbanker@bank.com");
            request.setPassword("password123");

            // Act
            UserResponse response = userService.createBanker(request);

            // Assert
            assertNotNull(response);
            assertEquals("newbanker", response.getUsername());
            assertEquals(Role.BANKER, response.getRole());
            verify(authServiceClient).registerCredentials(any());
        }

        @Test
        @DisplayName("Should throw exception when creating banker with existing username")
        void createBanker_UsernameExists_ThrowsException() {
            // Arrange
            mockSecurityContext(adminPrincipal);
            when(userRepository.existsByUsername("existinguser")).thenReturn(true);

            CreateUserRequest request = new CreateUserRequest();
            request.setUsername("existinguser");
            request.setEmail("new@bank.com");

            // Act & Assert
            assertThrows(ResourceAlreadyExistsException.class, () -> userService.createBanker(request));
        }

        @Test
        @DisplayName("Should get all bankers successfully")
        void getAllBankers_Success() {
            // Arrange
            when(userRepository.findByRole(Role.BANKER)).thenReturn(Arrays.asList(testBanker));

            // Act
            List<UserResponse> response = userService.getAllBankers();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
            assertEquals("janebanker", response.get(0).getUsername());
        }

        @Test
        @DisplayName("Should get banker by ID successfully")
        void getBankerById_Success() {
            // Arrange
            when(userRepository.findById(2L)).thenReturn(Optional.of(testBanker));

            // Act
            UserResponse response = userService.getBankerById(2L);

            // Assert
            assertNotNull(response);
            assertEquals("janebanker", response.getUsername());
            assertEquals(Role.BANKER, response.getRole());
        }

        @Test
        @DisplayName("Should throw exception when getting non-banker by ID")
        void getBankerById_NotBanker_ThrowsException() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> userService.getBankerById(1L));
        }

        @Test
        @DisplayName("Should update banker successfully")
        void updateBanker_Success() {
            // Arrange
            when(userRepository.findById(2L)).thenReturn(Optional.of(testBanker));
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            UpdateUserRequest request = new UpdateUserRequest();
            request.setFirstName("Janet");

            // Act
            UserResponse response = userService.updateBanker(2L, request);

            // Assert
            assertNotNull(response);
            assertEquals("Janet", response.getFirstName());
        }

        @Test
        @DisplayName("Should delete banker successfully")
        void deleteBanker_Success() {
            // Arrange
            when(userRepository.findById(2L)).thenReturn(Optional.of(testBanker));
            doNothing().when(userRepository).delete(testBanker);

            // Act & Assert
            assertDoesNotThrow(() -> userService.deleteBanker(2L));
            verify(userRepository).delete(testBanker);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existent banker")
        void deleteBanker_NotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> userService.deleteBanker(999L));
        }
    }

    @Nested
    @DisplayName("Banker Client Management Tests")
    class BankerClientManagementTests {

        @Test
        @DisplayName("Should create client successfully")
        void createClient_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);

            when(userRepository.existsByUsername("newclient")).thenReturn(false);
            when(userRepository.existsByEmail("newclient@example.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(20L);
                return user;
            });
            when(authServiceClient.registerCredentials(any())).thenReturn(ApiResponse.success(null));

            CreateUserRequest request = new CreateUserRequest();
            request.setFirstName("New");
            request.setLastName("Client");
            request.setUsername("newclient");
            request.setEmail("newclient@example.com");
            request.setPassword("password123");

            // Act
            UserResponse response = userService.createClient(request);

            // Assert
            assertNotNull(response);
            assertEquals("newclient", response.getUsername());
            assertEquals(Role.CLIENT, response.getRole());
            assertEquals(2L, response.getManagedById()); // Created by banker
            verify(authServiceClient).registerCredentials(any());
        }

        @Test
        @DisplayName("Should get clients by banker successfully")
        void getClientsByBanker_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(userRepository.findByRoleAndManagedById(Role.CLIENT, 2L)).thenReturn(Arrays.asList(testClient));

            // Act
            List<UserResponse> response = userService.getClientsByBanker();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
            assertEquals("bobclient", response.get(0).getUsername());
        }

        @Test
        @DisplayName("Should get client by ID successfully")
        void getClientById_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(userRepository.findById(3L)).thenReturn(Optional.of(testClient));

            // Act
            UserResponse response = userService.getClientById(3L);

            // Assert
            assertNotNull(response);
            assertEquals("bobclient", response.getUsername());
        }

        @Test
        @DisplayName("Should throw exception when getting client not managed by banker")
        void getClientById_NotManaged_ThrowsException() {
            // Arrange
            UserPrincipal otherBanker = new UserPrincipal(999L, "otherbanker", "BANKER");
            mockSecurityContext(otherBanker);
            when(userRepository.findById(3L)).thenReturn(Optional.of(testClient));

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> userService.getClientById(3L));
        }

        @Test
        @DisplayName("Should update client successfully")
        void updateClient_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(userRepository.findById(3L)).thenReturn(Optional.of(testClient));
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            UpdateUserRequest request = new UpdateUserRequest();
            request.setFirstName("Robert");

            // Act
            UserResponse response = userService.updateClient(3L, request);

            // Assert
            assertNotNull(response);
            assertEquals("Robert", response.getFirstName());
        }

        @Test
        @DisplayName("Should throw exception when updating client not managed by banker")
        void updateClient_NotManaged_ThrowsException() {
            // Arrange
            UserPrincipal otherBanker = new UserPrincipal(999L, "otherbanker", "BANKER");
            mockSecurityContext(otherBanker);
            when(userRepository.findById(3L)).thenReturn(Optional.of(testClient));

            UpdateUserRequest request = new UpdateUserRequest();
            request.setFirstName("Robert");

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> userService.updateClient(3L, request));
        }

        @Test
        @DisplayName("Should delete client successfully")
        void deleteClient_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(userRepository.findById(3L)).thenReturn(Optional.of(testClient));
            doNothing().when(userRepository).delete(testClient);

            // Act & Assert
            assertDoesNotThrow(() -> userService.deleteClient(3L));
            verify(userRepository).delete(testClient);
        }

        @Test
        @DisplayName("Should throw exception when deleting client not managed by banker")
        void deleteClient_NotManaged_ThrowsException() {
            // Arrange
            UserPrincipal otherBanker = new UserPrincipal(999L, "otherbanker", "BANKER");
            mockSecurityContext(otherBanker);
            when(userRepository.findById(3L)).thenReturn(Optional.of(testClient));

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> userService.deleteClient(3L));
        }
    }

    @Nested
    @DisplayName("Internal User Lookup Tests")
    class InternalUserLookupTests {

        @Test
        @DisplayName("Should get user by ID for internal services")
        void getUserById_Success() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

            // Act
            UserResponse response = userService.getUserById(1L);

            // Assert
            assertNotNull(response);
            assertEquals("johndoe", response.getUsername());
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void getUserById_NotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(999L));
        }
    }
}
