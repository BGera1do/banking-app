package com.banking_transaction_service.dto;

import com.banking_transaction_service.entity.AccountStatus;
import com.banking_transaction_service.entity.AccountType;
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
public class AccountResponse {
    private Long id;
    private String iban;
    private String currency;
    private BigDecimal balance;
    private AccountType accountType;
    private BigDecimal interestRate;
    private AccountStatus status;
    private Long ownerId;
    private boolean hasCard;
    private LocalDateTime createdAt;
}
