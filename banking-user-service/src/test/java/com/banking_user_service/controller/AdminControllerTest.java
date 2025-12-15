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
@DisplayName("AdminController Tests")
class AdminControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AdminController adminController;

    private UserResponse bankerResponse;

    @BeforeEach
    void setUp() {
        bankerResponse = UserResponse.builder()
                .id(1L)
                .firstName("Jane")
                .lastName("Banker")
                .username("janebanker")
                .email("jane@bank.com")
                .role(Role.BANKER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create banker successfully")
    void createBanker_Success() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest();
        request.setFirstName("Jane");
        request.setLastName("Banker");
        request.setUsername("janebanker");
        request.setEmail("jane@bank.com");
        request.setPassword("password123");

        when(userService.createBanker(any(CreateUserRequest.class))).thenReturn(bankerResponse);

        // Act
        ResponseEntity<ApiResponse<UserResponse>> response = adminController.createBanker(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("janebanker", response.getBody().getData().getUsername());
        assertEquals(Role.BANKER, response.getBody().getData().getRole());
    }

    @Test
    @DisplayName("Should get all bankers successfully")
    void getAllBankers_Success() {
        // Arrange
        List<UserResponse> bankers = Arrays.asList(bankerResponse);
        when(userService.getAllBankers()).thenReturn(bankers);

        // Act
        ResponseEntity<ApiResponse<List<UserResponse>>> response = adminController.getAllBankers();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    @DisplayName("Should get banker by ID successfully")
    void getBankerById_Success() {
        // Arrange
        when(userService.getBankerById(1L)).thenReturn(bankerResponse);

        // Act
        ResponseEntity<ApiResponse<UserResponse>> response = adminController.getBankerById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("janebanker", response.getBody().getData().getUsername());
    }

    @Test
    @DisplayName("Should update banker successfully")
    void updateBanker_Success() {
        // Arrange
        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Janet");

        UserResponse updatedResponse = UserResponse.builder()
                .id(1L)
                .firstName("Janet")
                .lastName("Banker")
                .username("janebanker")
                .email("jane@bank.com")
                .role(Role.BANKER)
                .build();

        when(userService.updateBanker(eq(1L), any(UpdateUserRequest.class))).thenReturn(updatedResponse);

        // Act
        ResponseEntity<ApiResponse<UserResponse>> response = adminController.updateBanker(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Janet", response.getBody().getData().getFirstName());
    }

    @Test
    @DisplayName("Should delete banker successfully")
    void deleteBanker_Success() {
        // Arrange
        doNothing().when(userService).deleteBanker(1L);

        // Act
        ResponseEntity<ApiResponse<Void>> response = adminController.deleteBanker(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(userService).deleteBanker(1L);
    }
}
