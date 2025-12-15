package com.banking_user_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking.common.model.Role;
import com.banking_user_service.dto.*;
import com.banking_user_service.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BankerController Tests")
class BankerControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private BankerController bankerController;

    private UserResponse clientResponse;

    @BeforeEach
    void setUp() {
        clientResponse = UserResponse.builder()
                .id(1L)
                .firstName("Bob")
                .lastName("Client")
                .username("bobclient")
                .email("bob@example.com")
                .role(Role.CLIENT)
                .managedById(10L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create client successfully")
    void createClient_Success() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest();
        request.setFirstName("Bob");
        request.setLastName("Client");
        request.setUsername("bobclient");
        request.setEmail("bob@example.com");
        request.setPassword("password123");

        when(userService.createClient(any(CreateUserRequest.class))).thenReturn(clientResponse);

        // Act
        ResponseEntity<ApiResponse<UserResponse>> response = bankerController.createClient(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("bobclient", response.getBody().getData().getUsername());
        assertEquals(Role.CLIENT, response.getBody().getData().getRole());
    }

    @Test
    @DisplayName("Should get all clients for banker")
    void getClients_Success() {
        // Arrange
        List<UserResponse> clients = Arrays.asList(clientResponse);
        when(userService.getClientsByBanker()).thenReturn(clients);

        // Act
        ResponseEntity<ApiResponse<List<UserResponse>>> response = bankerController.getClients();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    @DisplayName("Should get client by ID successfully")
    void getClientById_Success() {
        // Arrange
        when(userService.getClientById(1L)).thenReturn(clientResponse);

        // Act
        ResponseEntity<ApiResponse<UserResponse>> response = bankerController.getClientById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("bobclient", response.getBody().getData().getUsername());
    }

    @Test
    @DisplayName("Should update client successfully")
    void updateClient_Success() {
        // Arrange
        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Bobby");

        UserResponse updatedResponse = UserResponse.builder()
                .id(1L)
                .firstName("Bobby")
                .lastName("Client")
                .username("bobclient")
                .email("bob@example.com")
                .role(Role.CLIENT)
                .build();

        when(userService.updateClient(eq(1L), any(UpdateUserRequest.class))).thenReturn(updatedResponse);

        // Act
        ResponseEntity<ApiResponse<UserResponse>> response = bankerController.updateClient(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Bobby", response.getBody().getData().getFirstName());
    }

    @Test
    @DisplayName("Should delete client successfully")
    void deleteClient_Success() {
        // Arrange
        doNothing().when(userService).deleteClient(1L);

        // Act
        ResponseEntity<ApiResponse<Void>> response = bankerController.deleteClient(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(userService).deleteClient(1L);
    }
}
