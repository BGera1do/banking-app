package com.banking_transaction_service.service;

import com.banking.common.exception.BadRequestException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.security.SecurityUtils;
import com.banking.common.security.UserPrincipal;
import com.banking_transaction_service.dto.AccountRequestResponse;
import com.banking_transaction_service.dto.AccountResponse;
import com.banking_transaction_service.dto.ReviewRequest;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.repository.AccountRepository;
import com.banking_transaction_service.repository.AccountRequestRepository;
import com.banking_transaction_service.util.IbanGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountRequestRepository accountRequestRepository;
    private final IbanGenerator ibanGenerator;

    // Client methods
    @Transactional
    public AccountRequestResponse requestCurrentAccount() {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Client {} requesting new current account", principal.getUsername());

        AccountRequest request = AccountRequest.builder()
                .status(RequestStatus.PENDING)
                .clientId(principal.getUserId())
                .build();

        AccountRequest savedRequest = accountRequestRepository.save(request);
        log.info("Account request created with id: {}", savedRequest.getId());

        return mapToAccountRequestResponse(savedRequest);
    }

    public List<AccountResponse> getMyAccounts() {
        Long userId = SecurityUtils.getCurrentUserId();
        return accountRepository.findByOwnerId(userId).stream()
                .map(this::mapToAccountResponse)
                .collect(Collectors.toList());
    }

    public AccountResponse getAccountById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        if (!account.getOwnerId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to view this account");
        }

        return mapToAccountResponse(account);
    }

    public List<AccountResponse> getMyActiveCurrentAccounts() {
        Long userId = SecurityUtils.getCurrentUserId();
        return accountRepository.findByOwnerIdAndAccountTypeAndStatus(
                userId, AccountType.CURRENT, AccountStatus.ACTIVE
        ).stream()
                .filter(account -> account.getCard() == null)
                .map(this::mapToAccountResponse)
                .collect(Collectors.toList());
    }

    // Banker methods
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToAccountResponse)
                .collect(Collectors.toList());
    }

    public List<AccountRequestResponse> getPendingAccountRequests() {
        return accountRequestRepository.findByStatus(RequestStatus.PENDING).stream()
                .map(this::mapToAccountRequestResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccountResponse approveAccountRequest(Long requestId, ReviewRequest reviewRequest) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Banker {} approving account request: {}", principal.getUsername(), requestId);

        AccountRequest request = accountRequestRepository.findById(requestId)
                .orElseThrow(() -> new BadRequestException("Account request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Account request is not pending");
        }

        // Generate unique IBAN
        String iban;
        do {
            iban = ibanGenerator.generateIban();
        } while (accountRepository.existsByIban(iban));

        // Create the account
        Account account = Account.builder()
                .iban(iban)
                .currency("EUR")
                .balance(BigDecimal.ZERO)
                .accountType(AccountType.CURRENT)
                .interestRate(BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .ownerId(request.getClientId())
                .build();

        Account savedAccount = accountRepository.save(account);

        // Update the request
        request.setStatus(RequestStatus.APPROVED);
        request.setReviewedBy(principal.getUserId());
        request.setReviewNotes(reviewRequest != null ? reviewRequest.getNotes() : null);
        request.setReviewedAt(LocalDateTime.now());
        accountRequestRepository.save(request);

        log.info("Account created with IBAN: {} for client: {}", iban, request.getClientId());
        return mapToAccountResponse(savedAccount);
    }

    @Transactional
    public void rejectAccountRequest(Long requestId, ReviewRequest reviewRequest) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Banker {} rejecting account request: {}", principal.getUsername(), requestId);

        AccountRequest request = accountRequestRepository.findById(requestId)
                .orElseThrow(() -> new BadRequestException("Account request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Account request is not pending");
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setReviewedBy(principal.getUserId());
        request.setReviewNotes(reviewRequest != null ? reviewRequest.getNotes() : null);
        request.setReviewedAt(LocalDateTime.now());
        accountRequestRepository.save(request);

        log.info("Account request {} rejected", requestId);
    }

    @Transactional
    public Account createTechnicalAccount(Long ownerId, BigDecimal interestRate) {
        String iban;
        do {
            iban = ibanGenerator.generateIban();
        } while (accountRepository.existsByIban(iban));

        Account account = Account.builder()
                .iban(iban)
                .currency("EUR")
                .balance(BigDecimal.ZERO)
                .accountType(AccountType.TECHNICAL)
                .interestRate(interestRate)
                .status(AccountStatus.ACTIVE)
                .ownerId(ownerId)
                .build();

        return accountRepository.save(account);
    }

    private AccountResponse mapToAccountResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .iban(account.getIban())
                .currency(account.getCurrency())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .interestRate(account.getInterestRate())
                .status(account.getStatus())
                .ownerId(account.getOwnerId())
                .hasCard(account.getCard() != null)
                .createdAt(account.getCreatedAt())
                .build();
    }

    private AccountRequestResponse mapToAccountRequestResponse(AccountRequest request) {
        return AccountRequestResponse.builder()
                .id(request.getId())
                .status(request.getStatus())
                .clientId(request.getClientId())
                .reviewedBy(request.getReviewedBy())
                .reviewNotes(request.getReviewNotes())
                .createdAt(request.getCreatedAt())
                .reviewedAt(request.getReviewedAt())
                .build();
    }
}
