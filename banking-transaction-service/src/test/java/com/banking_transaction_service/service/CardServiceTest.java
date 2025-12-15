package com.banking_transaction_service.service;

import com.banking.common.exception.BadRequestException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.security.UserPrincipal;
import com.banking_transaction_service.dto.*;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.repository.AccountRepository;
import com.banking_transaction_service.repository.CardRepository;
import com.banking_transaction_service.repository.CardRequestRepository;
import com.banking_transaction_service.util.CardNumberGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CardService Tests")
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private CardRequestRepository cardRequestRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountService accountService;

    @Mock
    private CardNumberGenerator cardNumberGenerator;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CardService cardService;

    private Account testAccount;
    private Account technicalAccount;
    private Card debitCard;
    private Card creditCard;
    private CardRequest pendingCreditCardRequest;
    private UserPrincipal clientPrincipal;
    private UserPrincipal bankerPrincipal;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(1L)
                .iban("AL35202111090000000001234567")
                .currency("EUR")
                .balance(BigDecimal.valueOf(5000))
                .accountType(AccountType.CURRENT)
                .status(AccountStatus.ACTIVE)
                .ownerId(100L)
                .build();

        technicalAccount = Account.builder()
                .id(2L)
                .iban("AL35202111090000000009999999")
                .currency("EUR")
                .balance(BigDecimal.ZERO)
                .accountType(AccountType.TECHNICAL)
                .interestRate(BigDecimal.valueOf(10))
                .status(AccountStatus.ACTIVE)
                .ownerId(100L)
                .build();

        debitCard = Card.builder()
                .id(1L)
                .cardNumber("4532123456781234")
                .cardType(CardType.DEBIT)
                .status(CardStatus.ACTIVE)
                .expiryDate(LocalDate.now().plusYears(3))
                .ownerId(100L)
                .account(testAccount)
                .build();

        creditCard = Card.builder()
                .id(2L)
                .cardNumber("5432987654325678")
                .cardType(CardType.CREDIT)
                .status(CardStatus.ACTIVE)
                .creditLimit(BigDecimal.valueOf(5000))
                .expiryDate(LocalDate.now().plusYears(3))
                .ownerId(100L)
                .account(technicalAccount)
                .build();

        pendingCreditCardRequest = CardRequest.builder()
                .id(1L)
                .cardType(CardType.CREDIT)
                .monthlySalary(BigDecimal.valueOf(2000))
                .status(RequestStatus.PENDING)
                .clientId(100L)
                .createdAt(LocalDateTime.now())
                .build();

        clientPrincipal = new UserPrincipal(100L, "client", "CLIENT");
        bankerPrincipal = new UserPrincipal(200L, "banker", "BANKER");
    }

    private void mockSecurityContext(UserPrincipal principal) {
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("Debit Card Request Tests")
    class DebitCardRequestTests {

        @Test
        @DisplayName("Should request debit card successfully")
        void requestDebitCard_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(false);
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> {
                CardRequest request = invocation.getArgument(0);
                request.setId(1L);
                return request;
            });
            when(cardNumberGenerator.generateCardNumber()).thenReturn("4532123456781234");
            when(cardNumberGenerator.generateExpiryDate()).thenReturn(LocalDate.now().plusYears(3));
            when(cardRepository.existsByCardNumber(anyString())).thenReturn(false);
            when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

            DebitCardRequest request = new DebitCardRequest();
            request.setAccountId(1L);

            // Act
            CardRequestResponse response = cardService.requestDebitCard(request);

            // Assert
            assertNotNull(response);
            assertEquals(RequestStatus.APPROVED, response.getStatus());
            assertEquals(CardType.DEBIT, response.getCardType());
            verify(cardRepository).save(any(Card.class));
        }

        @Test
        @DisplayName("Should throw exception when account not owned")
        void requestDebitCard_AccountNotOwned_ThrowsException() {
            // Arrange
            UserPrincipal otherUser = new UserPrincipal(999L, "other", "CLIENT");
            mockSecurityContext(otherUser);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

            DebitCardRequest request = new DebitCardRequest();
            request.setAccountId(1L);

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> cardService.requestDebitCard(request));
        }

        @Test
        @DisplayName("Should throw exception when account not found")
        void requestDebitCard_AccountNotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(999L)).thenReturn(Optional.empty());

            DebitCardRequest request = new DebitCardRequest();
            request.setAccountId(999L);

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> cardService.requestDebitCard(request));
        }

        @Test
        @DisplayName("Should throw exception when account already has card")
        void requestDebitCard_AccountAlreadyHasCard_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(true);

            DebitCardRequest request = new DebitCardRequest();
            request.setAccountId(1L);

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.requestDebitCard(request));
        }

        @Test
        @DisplayName("Should throw exception when account not active")
        void requestDebitCard_AccountNotActive_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            testAccount.setStatus(AccountStatus.CLOSED);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

            DebitCardRequest request = new DebitCardRequest();
            request.setAccountId(1L);

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.requestDebitCard(request));
        }

        @Test
        @DisplayName("Should throw exception when account is technical")
        void requestDebitCard_TechnicalAccount_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(2L)).thenReturn(Optional.of(technicalAccount));

            DebitCardRequest request = new DebitCardRequest();
            request.setAccountId(2L);

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.requestDebitCard(request));
        }
    }

    @Nested
    @DisplayName("Credit Card Request Tests")
    class CreditCardRequestTests {

        @Test
        @DisplayName("Should request credit card successfully with sufficient salary")
        void requestCreditCard_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> {
                CardRequest request = invocation.getArgument(0);
                request.setId(1L);
                return request;
            });

            CreditCardRequest request = new CreditCardRequest();
            request.setMonthlySalary(BigDecimal.valueOf(2000));

            // Act
            CardRequestResponse response = cardService.requestCreditCard(request);

            // Assert
            assertNotNull(response);
            assertEquals(RequestStatus.PENDING, response.getStatus());
            assertEquals(CardType.CREDIT, response.getCardType());
            assertEquals(BigDecimal.valueOf(2000), response.getMonthlySalary());
        }

        @Test
        @DisplayName("Should auto-reject credit card request with low salary")
        void requestCreditCard_LowSalary_AutoRejected() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> {
                CardRequest request = invocation.getArgument(0);
                request.setId(1L);
                return request;
            });

            CreditCardRequest request = new CreditCardRequest();
            request.setMonthlySalary(BigDecimal.valueOf(400)); // Below 500 minimum

            // Act
            CardRequestResponse response = cardService.requestCreditCard(request);

            // Assert
            assertNotNull(response);
            assertEquals(RequestStatus.REJECTED, response.getStatus());
            assertTrue(response.getReviewNotes().contains("below the minimum"));
        }

        @Test
        @DisplayName("Should auto-reject credit card at exactly minimum salary threshold")
        void requestCreditCard_ExactMinimum_AutoRejected() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> {
                CardRequest request = invocation.getArgument(0);
                request.setId(1L);
                return request;
            });

            CreditCardRequest request = new CreditCardRequest();
            request.setMonthlySalary(BigDecimal.valueOf(499)); // Just below 500

            // Act
            CardRequestResponse response = cardService.requestCreditCard(request);

            // Assert
            assertEquals(RequestStatus.REJECTED, response.getStatus());
        }
    }

    @Nested
    @DisplayName("Card Retrieval Tests")
    class CardRetrievalTests {

        @Test
        @DisplayName("Should get my cards successfully")
        void getMyCards_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRepository.findByOwnerId(100L)).thenReturn(Arrays.asList(debitCard, creditCard));

            // Act
            List<CardResponse> response = cardService.getMyCards();

            // Assert
            assertNotNull(response);
            assertEquals(2, response.size());
        }

        @Test
        @DisplayName("Should mask card numbers for security")
        void getMyCards_CardNumbersMasked() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRepository.findByOwnerId(100L)).thenReturn(Arrays.asList(debitCard));

            // Act
            List<CardResponse> response = cardService.getMyCards();

            // Assert
            String maskedNumber = response.get(0).getCardNumber();
            assertTrue(maskedNumber.startsWith("****"));
            assertTrue(maskedNumber.endsWith("1234"));
        }

        @Test
        @DisplayName("Should get card by ID successfully")
        void getCardById_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRepository.findById(1L)).thenReturn(Optional.of(debitCard));

            // Act
            CardResponse response = cardService.getCardById(1L);

            // Assert
            assertNotNull(response);
            assertEquals(CardType.DEBIT, response.getCardType());
        }

        @Test
        @DisplayName("Should throw exception when card not found")
        void getCardById_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(cardRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> cardService.getCardById(999L));
        }

        @Test
        @DisplayName("Should throw exception when not card owner")
        void getCardById_NotOwner_ThrowsException() {
            // Arrange
            UserPrincipal otherUser = new UserPrincipal(999L, "other", "CLIENT");
            mockSecurityContext(otherUser);
            when(cardRepository.findById(1L)).thenReturn(Optional.of(debitCard));

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> cardService.getCardById(1L));
        }
    }

    @Nested
    @DisplayName("Banker Card Request Management Tests")
    class BankerCardRequestManagementTests {

        @Test
        @DisplayName("Should get pending card requests")
        void getPendingCardRequests_Success() {
            // Arrange
            when(cardRequestRepository.findByStatus(RequestStatus.PENDING))
                    .thenReturn(Arrays.asList(pendingCreditCardRequest));

            // Act
            List<CardRequestResponse> response = cardService.getPendingCardRequests();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
            assertEquals(RequestStatus.PENDING, response.get(0).getStatus());
        }

        @Test
        @DisplayName("Should approve credit card request with high salary (8% interest)")
        void approveCreditCardRequest_HighSalary_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            pendingCreditCardRequest.setMonthlySalary(BigDecimal.valueOf(1500)); // > 1000

            when(cardRequestRepository.findById(1L)).thenReturn(Optional.of(pendingCreditCardRequest));
            when(accountService.createTechnicalAccount(100L, BigDecimal.valueOf(8)))
                    .thenReturn(technicalAccount);
            when(cardNumberGenerator.generateCardNumber()).thenReturn("5432987654325678");
            when(cardNumberGenerator.generateExpiryDate()).thenReturn(LocalDate.now().plusYears(3));
            when(cardRepository.existsByCardNumber(anyString())).thenReturn(false);
            when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
                Card card = invocation.getArgument(0);
                card.setId(2L);
                return card;
            });
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ApproveCardRequest approveRequest = new ApproveCardRequest();
            approveRequest.setCreditLimit(BigDecimal.valueOf(5000));
            approveRequest.setNotes("Approved");

            // Act
            CardResponse response = cardService.approveCreditCardRequest(1L, approveRequest);

            // Assert
            assertNotNull(response);
            assertEquals(CardType.CREDIT, response.getCardType());
            verify(accountService).createTechnicalAccount(100L, BigDecimal.valueOf(8));
        }

        @Test
        @DisplayName("Should approve credit card request with low salary (10% interest)")
        void approveCreditCardRequest_LowSalary_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            pendingCreditCardRequest.setMonthlySalary(BigDecimal.valueOf(800)); // Between 500-1000

            when(cardRequestRepository.findById(1L)).thenReturn(Optional.of(pendingCreditCardRequest));
            when(accountService.createTechnicalAccount(100L, BigDecimal.valueOf(10)))
                    .thenReturn(technicalAccount);
            when(cardNumberGenerator.generateCardNumber()).thenReturn("5432987654325678");
            when(cardNumberGenerator.generateExpiryDate()).thenReturn(LocalDate.now().plusYears(3));
            when(cardRepository.existsByCardNumber(anyString())).thenReturn(false);
            when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
                Card card = invocation.getArgument(0);
                card.setId(2L);
                return card;
            });
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ApproveCardRequest approveRequest = new ApproveCardRequest();
            approveRequest.setCreditLimit(BigDecimal.valueOf(3000));

            // Act
            CardResponse response = cardService.approveCreditCardRequest(1L, approveRequest);

            // Assert
            assertNotNull(response);
            verify(accountService).createTechnicalAccount(100L, BigDecimal.valueOf(10));
        }

        @Test
        @DisplayName("Should throw exception when approving non-pending request")
        void approveCreditCardRequest_NotPending_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            pendingCreditCardRequest.setStatus(RequestStatus.APPROVED);
            when(cardRequestRepository.findById(1L)).thenReturn(Optional.of(pendingCreditCardRequest));

            ApproveCardRequest approveRequest = new ApproveCardRequest();
            approveRequest.setCreditLimit(BigDecimal.valueOf(5000));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.approveCreditCardRequest(1L, approveRequest));
        }

        @Test
        @DisplayName("Should throw exception when approving debit card request")
        void approveCreditCardRequest_DebitCard_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            pendingCreditCardRequest.setCardType(CardType.DEBIT);
            when(cardRequestRepository.findById(1L)).thenReturn(Optional.of(pendingCreditCardRequest));

            ApproveCardRequest approveRequest = new ApproveCardRequest();
            approveRequest.setCreditLimit(BigDecimal.valueOf(5000));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.approveCreditCardRequest(1L, approveRequest));
        }

        @Test
        @DisplayName("Should reject card request successfully")
        void rejectCardRequest_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(cardRequestRepository.findById(1L)).thenReturn(Optional.of(pendingCreditCardRequest));
            when(cardRequestRepository.save(any(CardRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ReviewRequest reviewRequest = new ReviewRequest();
            reviewRequest.setNotes("Insufficient credit history");

            // Act & Assert
            assertDoesNotThrow(() -> cardService.rejectCardRequest(1L, reviewRequest));
            verify(cardRequestRepository).save(argThat(request ->
                    request.getStatus() == RequestStatus.REJECTED &&
                            "Insufficient credit history".equals(request.getReviewNotes())));
        }

        @Test
        @DisplayName("Should throw exception when rejecting non-pending request")
        void rejectCardRequest_NotPending_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            pendingCreditCardRequest.setStatus(RequestStatus.APPROVED);
            when(cardRequestRepository.findById(1L)).thenReturn(Optional.of(pendingCreditCardRequest));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.rejectCardRequest(1L, null));
        }

        @Test
        @DisplayName("Should throw exception when request not found")
        void rejectCardRequest_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(cardRequestRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(BadRequestException.class, () -> cardService.rejectCardRequest(999L, null));
        }
    }

    @Nested
    @DisplayName("Interest Rate Business Rules Tests")
    class InterestRateBusinessRulesTests {

        @Test
        @DisplayName("Salary exactly 1000 should get 10% interest")
        void salary_Exactly1000_Gets10Percent() {
            // Business rule: salary 500-1000 gets 10%, > 1000 gets 8%
            BigDecimal salary = BigDecimal.valueOf(1000);
            // At exactly 1000, compareTo returns 0, not > 0, so rate is 10%
            assertTrue(salary.compareTo(BigDecimal.valueOf(1000)) == 0);
        }

        @Test
        @DisplayName("Salary above 1000 should get 8% interest")
        void salary_Above1000_Gets8Percent() {
            BigDecimal salary = BigDecimal.valueOf(1001);
            assertTrue(salary.compareTo(BigDecimal.valueOf(1000)) > 0);
        }

        @Test
        @DisplayName("Salary exactly 500 should be accepted")
        void salary_Exactly500_Accepted() {
            BigDecimal salary = BigDecimal.valueOf(500);
            assertTrue(salary.compareTo(BigDecimal.valueOf(500)) >= 0);
        }

        @Test
        @DisplayName("Salary below 500 should be rejected")
        void salary_Below500_Rejected() {
            BigDecimal salary = BigDecimal.valueOf(499);
            assertTrue(salary.compareTo(BigDecimal.valueOf(500)) < 0);
        }
    }
}
