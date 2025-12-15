package com.banking_transaction_service.dto;

import com.banking_transaction_service.entity.CardStatus;
import com.banking_transaction_service.entity.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardResponse {
    private Long id;
    private String cardNumber;
    private LocalDate expiryDate;
    private CardType cardType;
    private BigDecimal creditLimit;
    private CardStatus status;
    private Long accountId;
    private String accountIban;
    private Long ownerId;
    private LocalDateTime createdAt;
}
