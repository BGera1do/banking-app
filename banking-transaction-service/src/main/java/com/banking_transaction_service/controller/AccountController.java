package com.banking_transaction_service.controller;

import com.banking.common.dto.ApiResponse;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/request")
    public ResponseEntity<ApiResponse<AccountRequestResponse>> requestCurrentAccount() {
        log.info("Request for new current account");
        AccountRequestResponse response = accountService.requestCurrentAccount();
        return ResponseEntity.ok(ApiResponse.success("Account request submitted successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getMyAccounts() {
        log.info("Get my accounts request");
        List<AccountResponse> accounts = accountService.getMyAccounts();
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountById(@PathVariable Long id) {
        log.info("Get account by id: {}", id);
        AccountResponse account = accountService.getAccountById(id);
        return ResponseEntity.ok(ApiResponse.success(account));
    }

    @GetMapping("/available-for-debit-card")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAccountsAvailableForDebitCard() {
        log.info("Get accounts available for debit card");
        List<AccountResponse> accounts = accountService.getMyActiveCurrentAccounts();
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }
}
