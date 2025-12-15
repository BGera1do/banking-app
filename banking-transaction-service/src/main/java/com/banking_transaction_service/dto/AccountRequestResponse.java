package com.banking_transaction_service.dto;

import com.banking_transaction_service.entity.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRequestResponse {
    private Long id;
    private RequestStatus status;
    private Long clientId;
    private Long reviewedBy;
    private String reviewNotes;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
