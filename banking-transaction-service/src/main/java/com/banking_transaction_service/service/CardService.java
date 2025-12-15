package com.banking_transaction_service.service;

import com.banking.common.exception.BadRequestException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.security.SecurityUtils;
import com.banking.common.security.UserPrincipal;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.repository.AccountRepository;
import com.banking_transaction_service.repository.CardRepository;
import com.banking_transaction_service.repository.CardRequestRepository;
import com.banking_transaction_service.util.CardNumberGenerator;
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
public class CardService {

    private static final BigDecimal MIN_SALARY_FOR_CREDIT_CARD = new BigDecimal("500");
    private static final BigDecimal SALARY_THRESHOLD = new BigDecimal("1000");
    private static final BigDecimal INTEREST_RATE_LOW = new BigDecimal("10");
    private static final BigDecimal INTEREST_RATE_HIGH = new BigDecimal("8");

    private final CardRepository cardRepository;
    private final CardRequestRepository cardRequestRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;
    private final CardNumberGenerator cardNumberGenerator;

    // Client methods
    @Transactional
    public CardRequestResponse requestDebitCard(DebitCardRequest request) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Client {} requesting debit card for account: {}", principal.getUsername(), request.getAccountId());

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + request.getAccountId()));

        if (!account.getOwnerId().equals(principal.getUserId())) {
            throw new UnauthorizedException("You are not authorized to request a card for this account");
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Account must be active to request a debit card");
        }

        if (account.getAccountType() != AccountType.CURRENT) {
            throw new BadRequestException("Debit card can only be linked to a Current Account");
        }

        if (cardRepository.existsByAccountId(account.getId())) {
            throw new BadRequestException("This account already has a card linked");
        }

        CardRequest cardRequest = CardRequest.builder()
                .cardType(CardType.DEBIT)
                .selectedAccountId(account.getId())
                .status(RequestStatus.APPROVED)
                .clientId(principal.getUserId())
                .reviewedAt(LocalDateTime.now())
                .build();

        cardRequestRepository.save(cardRequest);
        createCard(CardType.DEBIT, account, null, principal.getUserId());

        log.info("Debit card created for account: {}", account.getIban());
        return mapToCardRequestResponse(cardRequest);
    }

    @Transactional
    public CardRequestResponse requestCreditCard(CreditCardRequest request) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Client {} requesting credit card with salary: {}", principal.getUsername(), request.getMonthlySalary());

        if (request.getMonthlySalary().compareTo(MIN_SALARY_FOR_CREDIT_CARD) < 0) {
            CardRequest cardRequest = CardRequest.builder()
                    .cardType(CardType.CREDIT)
                    .monthlySalary(request.getMonthlySalary())
                    .status(RequestStatus.REJECTED)
                    .clientId(principal.getUserId())
                    .reviewNotes("Monthly salary is below the minimum requirement of €500")
                    .reviewedAt(LocalDateTime.now())
                    .build();

            CardRequest savedRequest = cardRequestRepository.save(cardRequest);
            log.info("Credit card request auto-rejected due to low salary");
            return mapToCardRequestResponse(savedRequest);
        }

        CardRequest cardRequest = CardRequest.builder()
                .cardType(CardType.CREDIT)
                .monthlySalary(request.getMonthlySalary())
                .status(RequestStatus.PENDING)
                .clientId(principal.getUserId())
                .build();

        CardRequest savedRequest = cardRequestRepository.save(cardRequest);
        log.info("Credit card request created with id: {}", savedRequest.getId());
        return mapToCardRequestResponse(savedRequest);
    }

    public List<CardResponse> getMyCards() {
        Long userId = SecurityUtils.getCurrentUserId();
        return cardRepository.findByOwnerId(userId).stream()
                .map(this::mapToCardResponse)
                .collect(Collectors.toList());
    }

    public CardResponse getCardById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));

        if (!card.getOwnerId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to view this card");
        }

        return mapToCardResponse(card);
    }

    // Banker methods
    public List<CardRequestResponse> getPendingCardRequests() {
        return cardRequestRepository.findByStatus(RequestStatus.PENDING).stream()
                .map(this::mapToCardRequestResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CardResponse approveCreditCardRequest(Long requestId, ApproveCardRequest approveRequest) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Banker {} approving credit card request: {}", principal.getUsername(), requestId);

        CardRequest request = cardRequestRepository.findById(requestId)
                .orElseThrow(() -> new BadRequestException("Card request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Card request is not pending");
        }

        if (request.getCardType() != CardType.CREDIT) {
            throw new BadRequestException("This is not a credit card request");
        }

        BigDecimal interestRate;
        if (request.getMonthlySalary().compareTo(SALARY_THRESHOLD) > 0) {
            interestRate = INTEREST_RATE_HIGH;
        } else {
            interestRate = INTEREST_RATE_LOW;
        }

        Account technicalAccount = accountService.createTechnicalAccount(request.getClientId(), interestRate);
        Card card = createCard(CardType.CREDIT, technicalAccount, approveRequest.getCreditLimit(), request.getClientId());

        request.setStatus(RequestStatus.APPROVED);
        request.setCreditLimit(approveRequest.getCreditLimit());
        request.setReviewedBy(principal.getUserId());
        request.setReviewNotes(approveRequest.getNotes());
        request.setReviewedAt(LocalDateTime.now());
        cardRequestRepository.save(request);

        log.info("Credit card created with limit: {} and interest rate: {}%",
                approveRequest.getCreditLimit(), interestRate);
        return mapToCardResponse(card);
    }

    @Transactional
    public void rejectCardRequest(Long requestId, ReviewRequest reviewRequest) {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        log.info("Banker {} rejecting card request: {}", principal.getUsername(), requestId);

        CardRequest request = cardRequestRepository.findById(requestId)
                .orElseThrow(() -> new BadRequestException("Card request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Card request is not pending");
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setReviewedBy(principal.getUserId());
        request.setReviewNotes(reviewRequest != null ? reviewRequest.getNotes() : null);
        request.setReviewedAt(LocalDateTime.now());
        cardRequestRepository.save(request);

        log.info("Card request {} rejected", requestId);
    }

    private Card createCard(CardType cardType, Account account, BigDecimal creditLimit, Long ownerId) {
        String cardNumber;
        do {
            cardNumber = cardNumberGenerator.generateCardNumber();
        } while (cardRepository.existsByCardNumber(cardNumber));

        Card card = Card.builder()
                .cardNumber(cardNumber)
                .expiryDate(cardNumberGenerator.generateExpiryDate())
                .cardType(cardType)
                .creditLimit(creditLimit)
                .status(CardStatus.ACTIVE)
                .account(account)
                .ownerId(ownerId)
                .build();

        return cardRepository.save(card);
    }

    private CardResponse mapToCardResponse(Card card) {
        return CardResponse.builder()
                .id(card.getId())
                .cardNumber(maskCardNumber(card.getCardNumber()))
                .expiryDate(card.getExpiryDate())
                .cardType(card.getCardType())
                .creditLimit(card.getCreditLimit())
                .status(card.getStatus())
                .accountId(card.getAccount() != null ? card.getAccount().getId() : null)
                .accountIban(card.getAccount() != null ? card.getAccount().getIban() : null)
                .ownerId(card.getOwnerId())
                .createdAt(card.getCreatedAt())
                .build();
    }

    private CardRequestResponse mapToCardRequestResponse(CardRequest request) {
        return CardRequestResponse.builder()
                .id(request.getId())
                .cardType(request.getCardType())
                .monthlySalary(request.getMonthlySalary())
                .selectedAccountId(request.getSelectedAccountId())
                .status(request.getStatus())
                .creditLimit(request.getCreditLimit())
                .clientId(request.getClientId())
                .reviewedBy(request.getReviewedBy())
                .reviewNotes(request.getReviewNotes())
                .createdAt(request.getCreatedAt())
                .reviewedAt(request.getReviewedAt())
                .build();
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 16) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(12);
    }
}
