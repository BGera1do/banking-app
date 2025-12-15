package com.banking_transaction_service.service;

import com.banking.common.exception.BadRequestException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.security.UserPrincipal;
import com.banking_transaction_service.dto.TransactionResponse;
import com.banking_transaction_service.dto.TransferRequest;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.repository.AccountRepository;
import com.banking_transaction_service.repository.CardRepository;
import com.banking_transaction_service.repository.TransactionRepository;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService Tests")
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TransactionService transactionService;

    private Account sourceAccount;
    private Account destinationAccount;
    private Account technicalAccount;
    private Card debitCard;
    private Card creditCard;
    private Transaction transaction;
    private UserPrincipal clientPrincipal;

    @BeforeEach
    void setUp() {
        sourceAccount = Account.builder()
                .id(1L)
                .iban("AL35202111090000000001234567")
                .currency("EUR")
                .balance(BigDecimal.valueOf(5000))
                .accountType(AccountType.CURRENT)
                .interestRate(BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .ownerId(100L)
                .build();

        destinationAccount = Account.builder()
                .id(2L)
                .iban("AL35202111090000000009876543")
                .currency("EUR")
                .balance(BigDecimal.valueOf(1000))
                .accountType(AccountType.CURRENT)
                .status(AccountStatus.ACTIVE)
                .ownerId(200L)
                .build();

        technicalAccount = Account.builder()
                .id(3L)
                .iban("TECH123456789")
                .currency("EUR")
                .balance(BigDecimal.ZERO)
                .accountType(AccountType.TECHNICAL)
                .interestRate(BigDecimal.valueOf(10))
                .status(AccountStatus.ACTIVE)
                .ownerId(100L)
                .build();

        debitCard = Card.builder()
                .id(1L)
                .cardNumber("4532XXXXXXXX1234")
                .cardType(CardType.DEBIT)
                .status(CardStatus.ACTIVE)
                .ownerId(100L)
                .account(sourceAccount)
                .build();

        creditCard = Card.builder()
                .id(2L)
                .cardNumber("5432XXXXXXXX5678")
                .cardType(CardType.CREDIT)
                .status(CardStatus.ACTIVE)
                .creditLimit(BigDecimal.valueOf(5000))
                .ownerId(100L)
                .account(technicalAccount)
                .build();

        transaction = Transaction.builder()
                .id(1L)
                .amount(BigDecimal.valueOf(500))
                .currency("EUR")
                .transactionType(TransactionType.DEBIT)
                .sourceIban("AL35202111090000000001234567")
                .destinationIban("AL35202111090000000009876543")
                .description("Test transfer")
                .account(sourceAccount)
                .interestAmount(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .build();

        clientPrincipal = new UserPrincipal(100L, "client", "CLIENT");
    }

    private void mockSecurityContext(UserPrincipal principal) {
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("Debit Card Transfer Tests")
    class DebitCardTransferTests {

        @Test
        @DisplayName("Should transfer successfully from current account")
        void createTransfer_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(accountRepository.findByIban("AL35202111090000000009876543"))
                    .thenReturn(Optional.of(destinationAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(true);
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
                Transaction tx = invocation.getArgument(0);
                tx.setId(1L);
                return tx;
            });

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(500));
            request.setDescription("Test transfer");

            // Act
            TransactionResponse response = transactionService.createTransfer(request);

            // Assert
            assertNotNull(response);
            assertEquals(BigDecimal.valueOf(500), response.getAmount());
            assertEquals(TransactionType.DEBIT, response.getTransactionType());
            assertEquals(BigDecimal.valueOf(4500), sourceAccount.getBalance());
            assertEquals(BigDecimal.valueOf(1500), destinationAccount.getBalance());
        }

        @Test
        @DisplayName("Should throw exception when insufficient balance")
        void createTransfer_InsufficientBalance_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(accountRepository.findByIban("AL35202111090000000009876543"))
                    .thenReturn(Optional.of(destinationAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(true);

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(10000));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> transactionService.createTransfer(request));
        }
    }

    @Nested
    @DisplayName("Credit Card Transfer Tests")
    class CreditCardTransferTests {

        @Test
        @DisplayName("Should transfer with interest from technical account")
        void createTransfer_CreditCard_WithInterest() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(3L)).thenReturn(Optional.of(technicalAccount));
            when(accountRepository.findByIban("AL35202111090000000009876543"))
                    .thenReturn(Optional.of(destinationAccount));
            when(cardRepository.existsByAccountId(3L)).thenReturn(true);
            when(cardRepository.findByAccountId(3L)).thenReturn(Optional.of(creditCard));
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
                Transaction tx = invocation.getArgument(0);
                tx.setId(2L);
                return tx;
            });

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(3L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(1000));
            request.setDescription("Credit card payment");

            // Act
            TransactionResponse response = transactionService.createTransfer(request);

            // Assert
            assertNotNull(response);
            assertEquals(BigDecimal.valueOf(100).setScale(2), response.getInterestAmount());
        }

        @Test
        @DisplayName("Should throw exception when exceeds credit limit")
        void createTransfer_CreditCard_ExceedsCreditLimit_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(3L)).thenReturn(Optional.of(technicalAccount));
            when(accountRepository.findByIban("AL35202111090000000009876543"))
                    .thenReturn(Optional.of(destinationAccount));
            when(cardRepository.existsByAccountId(3L)).thenReturn(true);
            when(cardRepository.findByAccountId(3L)).thenReturn(Optional.of(creditCard));

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(3L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(10000));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should allow negative balance within credit limit")
        void createTransfer_CreditCard_AllowsNegativeBalance() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            technicalAccount.setBalance(BigDecimal.ZERO);

            when(accountRepository.findById(3L)).thenReturn(Optional.of(technicalAccount));
            when(accountRepository.findByIban("AL35202111090000000009876543"))
                    .thenReturn(Optional.of(destinationAccount));
            when(cardRepository.existsByAccountId(3L)).thenReturn(true);
            when(cardRepository.findByAccountId(3L)).thenReturn(Optional.of(creditCard));
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
                Transaction tx = invocation.getArgument(0);
                tx.setId(3L);
                return tx;
            });

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(3L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(2000));
            request.setDescription("Credit card payment");

            // Act
            TransactionResponse response = transactionService.createTransfer(request);

            // Assert
            assertNotNull(response);
            assertEquals(new BigDecimal("-2200.00"), technicalAccount.getBalance());
            assertEquals(BigDecimal.valueOf(3000), destinationAccount.getBalance());
        }
    }

    @Nested
    @DisplayName("Transfer Validation Tests")
    class TransferValidationTests {

        @Test
        @DisplayName("Should throw exception when not account owner")
        void createTransfer_NotOwner_ThrowsException() {
            // Arrange
            UserPrincipal otherUser = new UserPrincipal(999L, "other", "CLIENT");
            mockSecurityContext(otherUser);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should throw exception when account not active")
        void createTransfer_AccountNotActive_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            sourceAccount.setStatus(AccountStatus.CLOSED);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should throw exception when destination not found")
        void createTransfer_DestinationNotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(true);
            when(accountRepository.findByIban("NONEXISTENT")).thenReturn(Optional.empty());

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("NONEXISTENT");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should throw exception when transferring to same account")
        void createTransfer_ToSameAccount_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(true);
            when(accountRepository.findByIban("AL35202111090000000001234567"))
                    .thenReturn(Optional.of(sourceAccount));

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000001234567");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should throw exception when no card linked")
        void createTransfer_NoCardLinked_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(false);

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should throw exception when destination account not active")
        void createTransfer_DestinationNotActive_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            destinationAccount.setStatus(AccountStatus.CLOSED);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(cardRepository.existsByAccountId(1L)).thenReturn(true);
            when(accountRepository.findByIban("AL35202111090000000009876543"))
                    .thenReturn(Optional.of(destinationAccount));

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(1L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> transactionService.createTransfer(request));
        }

        @Test
        @DisplayName("Should throw exception when source account not found")
        void createTransfer_SourceNotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(999L)).thenReturn(Optional.empty());

            TransferRequest request = new TransferRequest();
            request.setSourceAccountId(999L);
            request.setDestinationIban("AL35202111090000000009876543");
            request.setAmount(BigDecimal.valueOf(500));

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> transactionService.createTransfer(request));
        }
    }

    @Nested
    @DisplayName("Transaction Retrieval Tests")
    class TransactionRetrievalTests {

        @Test
        @DisplayName("Should get my transactions")
        void getMyTransactions_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(transactionRepository.findByOwnerId(100L)).thenReturn(Arrays.asList(transaction));

            // Act
            List<TransactionResponse> response = transactionService.getMyTransactions();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
        }

        @Test
        @DisplayName("Should get transaction by ID")
        void getTransactionById_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

            // Act
            TransactionResponse response = transactionService.getTransactionById(1L);

            // Assert
            assertNotNull(response);
            assertEquals(BigDecimal.valueOf(500), response.getAmount());
        }

        @Test
        @DisplayName("Should throw exception when not transaction owner")
        void getTransactionById_NotOwner_ThrowsException() {
            // Arrange
            UserPrincipal otherUser = new UserPrincipal(999L, "other", "CLIENT");
            mockSecurityContext(otherUser);
            when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> transactionService.getTransactionById(1L));
        }

        @Test
        @DisplayName("Should get transactions by account ID")
        void getTransactionsByAccountId_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
            when(transactionRepository.findByAccountIdOrderByCreatedAtDesc(1L))
                    .thenReturn(Arrays.asList(transaction));

            // Act
            List<TransactionResponse> response = transactionService.getTransactionsByAccountId(1L);

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
        }

        @Test
        @DisplayName("Should get all transactions for banker")
        void getAllTransactions_Success() {
            // Arrange
            when(transactionRepository.findAll()).thenReturn(Arrays.asList(transaction));

            // Act
            List<TransactionResponse> response = transactionService.getAllTransactions();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
        }
    }
}
