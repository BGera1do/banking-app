package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.entity.AccountStatus;
import com.banking_transaction_service.entity.AccountType;
import com.banking_transaction_service.entity.RequestStatus;
import com.banking_transaction_service.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private AccountResponse accountResponse;
    private AccountRequestResponse accountRequestResponse;

    @BeforeEach
    void setUp() {
        accountResponse = AccountResponse.builder()
                .id(1L)
                .iban("AL35202111090000000001234567")
                .currency("EUR")
                .balance(BigDecimal.valueOf(5000))
                .accountType(AccountType.CURRENT)
                .status(AccountStatus.ACTIVE)
                .ownerId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        accountRequestResponse = AccountRequestResponse.builder()
                .id(1L)
                .status(RequestStatus.PENDING)
                .clientId(100L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void requestCurrentAccount_Success() {
        // Arrange
        when(accountService.requestCurrentAccount()).thenReturn(accountRequestResponse);

        // Act
        ResponseEntity<ApiResponse<AccountRequestResponse>> response = accountController.requestCurrentAccount();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(RequestStatus.PENDING, response.getBody().getData().getStatus());
    }

    @Test
    void getMyAccounts_Success() {
        // Arrange
        List<AccountResponse> accounts = Arrays.asList(accountResponse);
        when(accountService.getMyAccounts()).thenReturn(accounts);

        // Act
        ResponseEntity<ApiResponse<List<AccountResponse>>> response = accountController.getMyAccounts();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    void getAccountById_Success() {
        // Arrange
        when(accountService.getAccountById(1L)).thenReturn(accountResponse);

        // Act
        ResponseEntity<ApiResponse<AccountResponse>> response = accountController.getAccountById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("AL35202111090000000001234567", response.getBody().getData().getIban());
    }

    @Test
    void getAccountsAvailableForDebitCard_Success() {
        // Arrange
        List<AccountResponse> accounts = Arrays.asList(accountResponse);
        when(accountService.getMyActiveCurrentAccounts()).thenReturn(accounts);

        // Act
        ResponseEntity<ApiResponse<List<AccountResponse>>> response = accountController.getAccountsAvailableForDebitCard();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }
}
