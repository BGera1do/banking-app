package com.banking_transaction_service.dto;

import com.banking_transaction_service.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private String currency;
    private TransactionType transactionType;
    private String sourceIban;
    private String destinationIban;
    private String description;
    private Long accountId;
    private BigDecimal interestAmount;
    private LocalDateTime createdAt;
}
