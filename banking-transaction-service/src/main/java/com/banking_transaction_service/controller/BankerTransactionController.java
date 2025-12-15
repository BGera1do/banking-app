package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.service.AccountService;
import com.banking_transaction_service.service.CardService;
import com.banking_transaction_service.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banker")
@RequiredArgsConstructor
@Slf4j
public class BankerTransactionController {

    private final AccountService accountService;
    private final CardService cardService;
    private final TransactionService transactionService;

    // Account management
    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAllAccounts() {
        log.info("Banker: Get all accounts");
        List<AccountResponse> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/account-requests")
    public ResponseEntity<ApiResponse<List<AccountRequestResponse>>> getPendingAccountRequests() {
        log.info("Banker: Get pending account requests");
        List<AccountRequestResponse> requests = accountService.getPendingAccountRequests();
        return ResponseEntity.ok(ApiResponse.success(requests));
    }

    @PutMapping("/account-requests/{id}/approve")
    public ResponseEntity<ApiResponse<AccountResponse>> approveAccountRequest(
            @PathVariable Long id,
            @RequestBody(required = false) ReviewRequest request) {
        log.info("Banker: Approve account request: {}", id);
        AccountResponse account = accountService.approveAccountRequest(id, request);
        return ResponseEntity.ok(ApiResponse.success("Account approved and created successfully", account));
    }

    @PutMapping("/account-requests/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectAccountRequest(
            @PathVariable Long id,
            @RequestBody(required = false) ReviewRequest request) {
        log.info("Banker: Reject account request: {}", id);
        accountService.rejectAccountRequest(id, request);
        return ResponseEntity.ok(ApiResponse.success("Account request rejected", null));
    }

    // Card management
    @GetMapping("/card-requests")
    public ResponseEntity<ApiResponse<List<CardRequestResponse>>> getPendingCardRequests() {
        log.info("Banker: Get pending card requests");
        List<CardRequestResponse> requests = cardService.getPendingCardRequests();
        return ResponseEntity.ok(ApiResponse.success(requests));
    }

    @PutMapping("/card-requests/{id}/approve")
    public ResponseEntity<ApiResponse<CardResponse>> approveCardRequest(
            @PathVariable Long id,
            @Valid @RequestBody ApproveCardRequest request) {
        log.info("Banker: Approve card request: {}", id);
        CardResponse card = cardService.approveCreditCardRequest(id, request);
        return ResponseEntity.ok(ApiResponse.success("Credit card approved and created successfully", card));
    }

    @PutMapping("/card-requests/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectCardRequest(
            @PathVariable Long id,
            @RequestBody(required = false) ReviewRequest request) {
        log.info("Banker: Reject card request: {}", id);
        cardService.rejectCardRequest(id, request);
        return ResponseEntity.ok(ApiResponse.success("Card request rejected", null));
    }

    // Transaction management
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getAllTransactions() {
        log.info("Banker: Get all transactions");
        List<TransactionResponse> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}
