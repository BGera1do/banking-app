package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.entity.CardStatus;
import com.banking_transaction_service.entity.CardType;
import com.banking_transaction_service.entity.RequestStatus;
import com.banking_transaction_service.service.CardService;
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
class CardControllerTest {

    @Mock
    private CardService cardService;

    @InjectMocks
    private CardController cardController;

    private CardResponse cardResponse;
    private CardRequestResponse cardRequestResponse;

    @BeforeEach
    void setUp() {
        cardResponse = CardResponse.builder()
                .id(1L)
                .cardNumber("4111111111111111")
                .expiryDate(LocalDate.now().plusYears(3))
                .cardType(CardType.DEBIT)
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
    }

    @Test
    void requestDebitCard_Success() {
        // Arrange
        DebitCardRequest request = new DebitCardRequest();
        request.setAccountId(1L);

        CardRequestResponse debitCardRequestResponse = CardRequestResponse.builder()
                .id(1L)
                .cardType(CardType.DEBIT)
                .status(RequestStatus.APPROVED)
                .selectedAccountId(1L)
                .clientId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        when(cardService.requestDebitCard(any(DebitCardRequest.class))).thenReturn(debitCardRequestResponse);

        // Act
        ResponseEntity<ApiResponse<CardRequestResponse>> response = cardController.requestDebitCard(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(CardType.DEBIT, response.getBody().getData().getCardType());
    }

    @Test
    void requestCreditCard_Success() {
        // Arrange
        CreditCardRequest request = new CreditCardRequest();
        request.setMonthlySalary(BigDecimal.valueOf(5000));

        when(cardService.requestCreditCard(any(CreditCardRequest.class))).thenReturn(cardRequestResponse);

        // Act
        ResponseEntity<ApiResponse<CardRequestResponse>> response = cardController.requestCreditCard(request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(CardType.CREDIT, response.getBody().getData().getCardType());
    }

    @Test
    void getMyCards_Success() {
        // Arrange
        List<CardResponse> cards = Arrays.asList(cardResponse);
        when(cardService.getMyCards()).thenReturn(cards);

        // Act
        ResponseEntity<ApiResponse<List<CardResponse>>> response = cardController.getMyCards();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
    }

    @Test
    void getCardById_Success() {
        // Arrange
        when(cardService.getCardById(1L)).thenReturn(cardResponse);

        // Act
        ResponseEntity<ApiResponse<CardResponse>> response = cardController.getCardById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("4111111111111111", response.getBody().getData().getCardNumber());
    }
}
