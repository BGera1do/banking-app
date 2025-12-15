package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.entity.TransactionType;
import com.banking_transaction_service.service.TransactionService;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private TransactionResponse transactionResponse;

    @BeforeEach
    void setUp() {
        transactionResponse = TransactionResponse.builder()
                .id(1L)
                .sourceIban("AL35202111090000000001234567")
                .destinationIban("AL35202111090000000007654321")
                .amount(BigDecimal.valueOf(100))
                .currency("EUR")
                .transactionType(TransactionType.DEBIT)
                .description("Test transfer")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createTransfer_Success() {
        // Arrange
        TransferRequest request = new TransferRequest();
        request.setSourceAccountId(1L);
        request.setDestinationIban("AL35202111090000000007654321");
        request.setAmount(BigDecimal.valueOf(100));

        when(transactionService.createTransfer(any(TransferRequest.class))).thenReturn(transactionResponse);

        // Act
        ResponseEntity<ApiResponse<TransactionResponse>> response = transactionController.createTransfer(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(BigDecimal.valueOf(100), response.getBody().getData().getAmount());
    }

    @Test
    void getMyTransactions_Success() {
        // Arrange
        List<TransactionResponse> transactions = Arrays.asList(transactionResponse);
        when(transactionService.getMyTransactions()).thenReturn(transactions);

        // Act
        ResponseEntity<ApiResponse<List<TransactionResponse>>> response = transactionController.getMyTransactions();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    void getTransactionById_Success() {
        // Arrange
        when(transactionService.getTransactionById(1L)).thenReturn(transactionResponse);

        // Act
        ResponseEntity<ApiResponse<TransactionResponse>> response = transactionController.getTransactionById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test transfer", response.getBody().getData().getDescription());
    }

    @Test
    void getTransactionsByAccount_Success() {
        // Arrange
        List<TransactionResponse> transactions = Arrays.asList(transactionResponse);
        when(transactionService.getTransactionsByAccountId(1L)).thenReturn(transactions);

        // Act
        ResponseEntity<ApiResponse<List<TransactionResponse>>> response = transactionController.getTransactionsByAccount(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }
}
