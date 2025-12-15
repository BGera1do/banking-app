package com.banking_transaction_service.dto;

import com.banking_transaction_service.entity.CardType;
import com.banking_transaction_service.entity.RequestStatus;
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
public class CardRequestResponse {
    private Long id;
    private CardType cardType;
    private BigDecimal monthlySalary;
    private Long selectedAccountId;
    private RequestStatus status;
    private BigDecimal creditLimit;
    private Long clientId;
    private Long reviewedBy;
    private String reviewNotes;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
