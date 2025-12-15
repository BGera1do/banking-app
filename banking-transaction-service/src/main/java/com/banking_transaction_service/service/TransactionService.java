package com.banking_transaction_service.service;

import com.banking.common.exception.BadRequestException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.security.SecurityUtils;
import com.banking.common.security.UserPrincipal;
import com.banking_transaction_service.dto.TransactionResponse;
import com.banking_transaction_service.dto.TransferRequest;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.repository.AccountRepository;
import com.banking_transaction_service.repository.CardRepository;
import com.banking_transaction_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;

    @Transactional
    public TransactionResponse createTransfer(TransferRequest request) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Client {} creating transfer from account {} to IBAN {}",
                principal.getUsername(), request.getSourceAccountId(), request.getDestinationIban());

        // Get source account
        Account sourceAccount = accountRepository.findById(request.getSourceAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));

        // Verify ownership
        if (!sourceAccount.getOwnerId().equals(principal.getUserId())) {
            throw new UnauthorizedException("You are not authorized to transfer from this account");
        }

        // Check if account is active
        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Source account is not active");
        }

        // Check if account has a card linked
        if (!cardRepository.existsByAccountId(sourceAccount.getId())) {
            throw new BadRequestException("Account must be linked to a card to perform transactions");
        }

        // Get destination account
        Account destinationAccount = accountRepository.findByIban(request.getDestinationIban())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found with IBAN: " + request.getDestinationIban()));

        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Destination account is not active");
        }

        // Cannot transfer to same account
        if (sourceAccount.getId().equals(destinationAccount.getId())) {
            throw new BadRequestException("Cannot transfer to the same account");
        }

        BigDecimal amount = request.getAmount();
        BigDecimal interestAmount = BigDecimal.ZERO;
        BigDecimal totalDebitAmount = amount;

        // Check balance based on account type
        if (sourceAccount.getAccountType() == AccountType.CURRENT) {
            if (sourceAccount.getBalance().compareTo(amount) < 0) {
                throw new BadRequestException("Insufficient balance in current account");
            }
        } else if (sourceAccount.getAccountType() == AccountType.TECHNICAL) {
            Card card = cardRepository.findByAccountId(sourceAccount.getId())
                    .orElseThrow(() -> new BadRequestException("No card linked to this account"));

            BigDecimal interestRate = sourceAccount.getInterestRate();
            interestAmount = amount.multiply(interestRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            totalDebitAmount = amount.add(interestAmount);

            BigDecimal potentialBalance = sourceAccount.getBalance().subtract(totalDebitAmount);
            BigDecimal negativeLimitAllowed = card.getCreditLimit().negate();

            if (potentialBalance.compareTo(negativeLimitAllowed) < 0) {
                throw new BadRequestException("Transaction exceeds credit limit");
            }
        }

        // Update balances
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(totalDebitAmount));
        destinationAccount.setBalance(destinationAccount.getBalance().add(amount));

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        // Create DEBIT transaction for source account
        Transaction debitTransaction = Transaction.builder()
                .amount(totalDebitAmount)
                .currency("EUR")
                .transactionType(TransactionType.DEBIT)
                .sourceIban(sourceAccount.getIban())
                .destinationIban(destinationAccount.getIban())
                .description(request.getDescription())
                .account(sourceAccount)
                .interestAmount(interestAmount)
                .build();

        transactionRepository.save(debitTransaction);

        // Create CREDIT transaction for destination account
        Transaction creditTransaction = Transaction.builder()
                .amount(amount)
                .currency("EUR")
                .transactionType(TransactionType.CREDIT)
                .sourceIban(sourceAccount.getIban())
                .destinationIban(destinationAccount.getIban())
                .description(request.getDescription())
                .account(destinationAccount)
                .interestAmount(BigDecimal.ZERO)
                .build();

        transactionRepository.save(creditTransaction);

        log.info("Transfer completed: {} EUR from {} to {}", amount, sourceAccount.getIban(), destinationAccount.getIban());

        return mapToTransactionResponse(debitTransaction);
    }

    public List<TransactionResponse> getMyTransactions() {
        Long userId = SecurityUtils.getCurrentUserId();
        return transactionRepository.findByOwnerId(userId).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    public TransactionResponse getTransactionById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Transaction not found with id: " + id));

        if (!transaction.getAccount().getOwnerId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to view this transaction");
        }

        return mapToTransactionResponse(transaction);
    }

    public List<TransactionResponse> getTransactionsByAccountId(Long accountId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        if (!account.getOwnerId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to view transactions for this account");
        }

        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    // Banker methods
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse mapToTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .transactionType(transaction.getTransactionType())
                .sourceIban(transaction.getSourceIban())
                .destinationIban(transaction.getDestinationIban())
                .description(transaction.getDescription())
                .accountId(transaction.getAccount().getId())
                .interestAmount(transaction.getInterestAmount())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
