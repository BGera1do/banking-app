package com.banking_transaction_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRequest {
    
    @NotNull(message = "Monthly salary is required")
    @Positive(message = "Monthly salary must be positive")
    private BigDecimal monthlySalary;
}
