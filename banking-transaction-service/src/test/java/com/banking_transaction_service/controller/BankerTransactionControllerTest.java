package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.service.AccountService;
import com.banking_transaction_service.service.CardService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankerTransactionControllerTest {

    @Mock
    private AccountService accountService;

    @Mock
    private CardService cardService;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private BankerTransactionController bankerTransactionController;

    private AccountResponse accountResponse;
    private AccountRequestResponse accountRequestResponse;
    private CardResponse cardResponse;
    private CardRequestResponse cardRequestResponse;
    private TransactionResponse transactionResponse;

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

        cardResponse = CardResponse.builder()
                .id(1L)
                .cardNumber("4111111111111111")
                .expiryDate(LocalDate.now().plusYears(3))
                .cardType(CardType.CREDIT)
                .creditLimit(BigDecimal.valueOf(5000))
                .status(CardStatus.ACTIVE)
                .accountId(1L)
                .ownerId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        cardRequestResponse = CardRequestResponse.builder()
                .id(1L)
                .cardType(CardType.CREDIT)
                .status(RequestStatus.PENDING)
                .monthlySalary(BigDecimal.valueOf(5000))
                .clientId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        transactionResponse = TransactionResponse.builder()
                .id(1L)
                .sourceIban("AL35202111090000000001234567")
                .destinationIban("AL35202111090000000007654321")
                .amount(BigDecimal.valueOf(100))
                .currency("EUR")
                .transactionType(TransactionType.DEBIT)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getAllAccounts_Success() {
        // Arrange
        List<AccountResponse> accounts = Arrays.asList(accountResponse);
        when(accountService.getAllAccounts()).thenReturn(accounts);

        // Act
        ResponseEntity<ApiResponse<List<AccountResponse>>> response = bankerTransactionController.getAllAccounts();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    void getPendingAccountRequests_Success() {
        // Arrange
        List<AccountRequestResponse> requests = Arrays.asList(accountRequestResponse);
        when(accountService.getPendingAccountRequests()).thenReturn(requests);

        // Act
        ResponseEntity<ApiResponse<List<AccountRequestResponse>>> response = bankerTransactionController.getPendingAccountRequests();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    void approveAccountRequest_Success() {
        // Arrange
        ReviewRequest request = new ReviewRequest();
        request.setNotes("Approved");

        when(accountService.approveAccountRequest(eq(1L), any(ReviewRequest.class))).thenReturn(accountResponse);

        // Act
        ResponseEntity<ApiResponse<AccountResponse>> response = bankerTransactionController.approveAccountRequest(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(AccountStatus.ACTIVE, response.getBody().getData().getStatus());
    }

    @Test
    void rejectAccountRequest_Success() {
        // Arrange
        ReviewRequest request = new ReviewRequest();
        request.setNotes("Rejected");

        doNothing().when(accountService).rejectAccountRequest(eq(1L), any(ReviewRequest.class));

        // Act
        ResponseEntity<ApiResponse<Void>> response = bankerTransactionController.rejectAccountRequest(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService).rejectAccountRequest(eq(1L), any(ReviewRequest.class));
    }

    @Test
    void getPendingCardRequests_Success() {
        // Arrange
        List<CardRequestResponse> requests = Arrays.asList(cardRequestResponse);
        when(cardService.getPendingCardRequests()).thenReturn(requests);

        // Act
        ResponseEntity<ApiResponse<List<CardRequestResponse>>> response = bankerTransactionController.getPendingCardRequests();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    void approveCardRequest_Success() {
        // Arrange
        ApproveCardRequest request = new ApproveCardRequest();
        request.setCreditLimit(BigDecimal.valueOf(5000));

        when(cardService.approveCreditCardRequest(eq(1L), any(ApproveCardRequest.class))).thenReturn(cardResponse);

        // Act
        ResponseEntity<ApiResponse<CardResponse>> response = bankerTransactionController.approveCardRequest(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(CardType.CREDIT, response.getBody().getData().getCardType());
    }

    @Test
    void rejectCardRequest_Success() {
        // Arrange
        ReviewRequest request = new ReviewRequest();
        request.setNotes("Rejected - insufficient income");

        doNothing().when(cardService).rejectCardRequest(eq(1L), any(ReviewRequest.class));

        // Act
        ResponseEntity<ApiResponse<Void>> response = bankerTransactionController.rejectCardRequest(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cardService).rejectCardRequest(eq(1L), any(ReviewRequest.class));
    }

    @Test
    void getAllTransactions_Success() {
        // Arrange
        List<TransactionResponse> transactions = Arrays.asList(transactionResponse);
        when(transactionService.getAllTransactions()).thenReturn(transactions);

        // Act
        ResponseEntity<ApiResponse<List<TransactionResponse>>> response = bankerTransactionController.getAllTransactions();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }
}
