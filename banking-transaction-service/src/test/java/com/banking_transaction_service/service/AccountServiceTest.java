package com.banking_transaction_service.service;

import com.banking.common.exception.BadRequestException;
import com.banking.common.exception.ResourceNotFoundException;
import com.banking.common.exception.UnauthorizedException;
import com.banking.common.security.UserPrincipal;
import com.banking_transaction_service.dto.AccountRequestResponse;
import com.banking_transaction_service.dto.AccountResponse;
import com.banking_transaction_service.dto.ReviewRequest;
import com.banking_transaction_service.entity.*;
import com.banking_transaction_service.repository.AccountRepository;
import com.banking_transaction_service.repository.AccountRequestRepository;
import com.banking_transaction_service.util.IbanGenerator;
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
@DisplayName("AccountService Tests")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountRequestRepository accountRequestRepository;

    @Mock
    private IbanGenerator ibanGenerator;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AccountService accountService;

    private Account testAccount;
    private Account technicalAccount;
    private AccountRequest testAccountRequest;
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
                .interestRate(BigDecimal.ZERO)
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

        testAccountRequest = AccountRequest.builder()
                .id(1L)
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
    @DisplayName("Client Account Operations")
    class ClientAccountOperations {

        @Test
        @DisplayName("Should request new current account successfully")
        void requestCurrentAccount_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRequestRepository.save(any(AccountRequest.class))).thenAnswer(invocation -> {
                AccountRequest request = invocation.getArgument(0);
                request.setId(1L);
                return request;
            });

            // Act
            AccountRequestResponse response = accountService.requestCurrentAccount();

            // Assert
            assertNotNull(response);
            assertEquals(RequestStatus.PENDING, response.getStatus());
            assertEquals(100L, response.getClientId());
            verify(accountRequestRepository).save(any(AccountRequest.class));
        }

        @Test
        @DisplayName("Should get my accounts successfully")
        void getMyAccounts_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findByOwnerId(100L)).thenReturn(Arrays.asList(testAccount));

            // Act
            List<AccountResponse> response = accountService.getMyAccounts();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
            assertEquals("AL35202111090000000001234567", response.get(0).getIban());
            assertEquals(AccountType.CURRENT, response.get(0).getAccountType());
        }

        @Test
        @DisplayName("Should get account by ID successfully")
        void getAccountById_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

            // Act
            AccountResponse response = accountService.getAccountById(1L);

            // Assert
            assertNotNull(response);
            assertEquals(testAccount.getIban(), response.getIban());
            assertEquals(BigDecimal.valueOf(5000), response.getBalance());
        }

        @Test
        @DisplayName("Should throw exception when accessing account not owned")
        void getAccountById_NotOwner_ThrowsException() {
            // Arrange
            UserPrincipal otherUser = new UserPrincipal(999L, "other", "CLIENT");
            mockSecurityContext(otherUser);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

            // Act & Assert
            assertThrows(UnauthorizedException.class, () -> accountService.getAccountById(1L));
        }

        @Test
        @DisplayName("Should throw exception when account not found")
        void getAccountById_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> accountService.getAccountById(999L));
        }

        @Test
        @DisplayName("Should get active current accounts without cards")
        void getMyActiveCurrentAccounts_Success() {
            // Arrange
            mockSecurityContext(clientPrincipal);
            when(accountRepository.findByOwnerIdAndAccountTypeAndStatus(
                    100L, AccountType.CURRENT, AccountStatus.ACTIVE))
                    .thenReturn(Arrays.asList(testAccount));

            // Act
            List<AccountResponse> response = accountService.getMyActiveCurrentAccounts();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
        }
    }

    @Nested
    @DisplayName("Banker Account Management")
    class BankerAccountManagement {

        @Test
        @DisplayName("Should get all accounts")
        void getAllAccounts_Success() {
            // Arrange
            when(accountRepository.findAll()).thenReturn(Arrays.asList(testAccount, technicalAccount));

            // Act
            List<AccountResponse> response = accountService.getAllAccounts();

            // Assert
            assertNotNull(response);
            assertEquals(2, response.size());
        }

        @Test
        @DisplayName("Should get pending account requests")
        void getPendingAccountRequests_Success() {
            // Arrange
            when(accountRequestRepository.findByStatus(RequestStatus.PENDING))
                    .thenReturn(Arrays.asList(testAccountRequest));

            // Act
            List<AccountRequestResponse> response = accountService.getPendingAccountRequests();

            // Assert
            assertNotNull(response);
            assertEquals(1, response.size());
            assertEquals(RequestStatus.PENDING, response.get(0).getStatus());
        }

        @Test
        @DisplayName("Should approve account request successfully")
        void approveAccountRequest_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(accountRequestRepository.findById(1L)).thenReturn(Optional.of(testAccountRequest));
            when(ibanGenerator.generateIban()).thenReturn("AL35202111090000000009876543");
            when(accountRepository.existsByIban(anyString())).thenReturn(false);
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account account = invocation.getArgument(0);
                account.setId(2L);
                return account;
            });
            when(accountRequestRepository.save(any(AccountRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ReviewRequest reviewRequest = new ReviewRequest();
            reviewRequest.setNotes("Approved");

            // Act
            AccountResponse response = accountService.approveAccountRequest(1L, reviewRequest);

            // Assert
            assertNotNull(response);
            assertEquals("AL35202111090000000009876543", response.getIban());
            assertEquals(AccountStatus.ACTIVE, response.getStatus());
            assertEquals(AccountType.CURRENT, response.getAccountType());
            assertEquals(BigDecimal.ZERO, response.getBalance());
        }

        @Test
        @DisplayName("Should throw exception when approving already processed request")
        void approveAccountRequest_AlreadyProcessed_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            testAccountRequest.setStatus(RequestStatus.APPROVED);
            when(accountRequestRepository.findById(1L)).thenReturn(Optional.of(testAccountRequest));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> accountService.approveAccountRequest(1L, null));
        }

        @Test
        @DisplayName("Should throw exception when request not found")
        void approveAccountRequest_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(accountRequestRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(BadRequestException.class, () -> accountService.approveAccountRequest(999L, null));
        }

        @Test
        @DisplayName("Should reject account request successfully")
        void rejectAccountRequest_Success() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            when(accountRequestRepository.findById(1L)).thenReturn(Optional.of(testAccountRequest));
            when(accountRequestRepository.save(any(AccountRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ReviewRequest reviewRequest = new ReviewRequest();
            reviewRequest.setNotes("Rejected due to incomplete documents");

            // Act & Assert
            assertDoesNotThrow(() -> accountService.rejectAccountRequest(1L, reviewRequest));
            verify(accountRequestRepository).save(argThat(request ->
                    request.getStatus() == RequestStatus.REJECTED &&
                            "Rejected due to incomplete documents".equals(request.getReviewNotes())));
        }

        @Test
        @DisplayName("Should throw exception when rejecting already processed request")
        void rejectAccountRequest_AlreadyProcessed_ThrowsException() {
            // Arrange
            mockSecurityContext(bankerPrincipal);
            testAccountRequest.setStatus(RequestStatus.REJECTED);
            when(accountRequestRepository.findById(1L)).thenReturn(Optional.of(testAccountRequest));

            // Act & Assert
            assertThrows(BadRequestException.class, () -> accountService.rejectAccountRequest(1L, null));
        }
    }

    @Nested
    @DisplayName("Technical Account Creation")
    class TechnicalAccountCreation {

        @Test
        @DisplayName("Should create technical account successfully")
        void createTechnicalAccount_Success() {
            // Arrange
            when(ibanGenerator.generateIban()).thenReturn("AL35202111090000000008888888");
            when(accountRepository.existsByIban(anyString())).thenReturn(false);
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account account = invocation.getArgument(0);
                account.setId(3L);
                return account;
            });

            // Act
            Account result = accountService.createTechnicalAccount(100L, BigDecimal.valueOf(10));

            // Assert
            assertNotNull(result);
            assertEquals(AccountType.TECHNICAL, result.getAccountType());
            assertEquals(BigDecimal.valueOf(10), result.getInterestRate());
            assertEquals(AccountStatus.ACTIVE, result.getStatus());
            assertEquals(100L, result.getOwnerId());
        }
    }
}
