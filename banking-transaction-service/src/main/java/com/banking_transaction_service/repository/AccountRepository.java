package com.banking_transaction_service.repository;

import com.banking_transaction_service.entity.Account;
import com.banking_transaction_service.entity.AccountStatus;
import com.banking_transaction_service.entity.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    Optional<Account> findByIban(String iban);
    
    List<Account> findByOwnerId(Long ownerId);
    
    List<Account> findByOwnerIdAndStatus(Long ownerId, AccountStatus status);
    
    List<Account> findByOwnerIdAndAccountTypeAndStatus(Long ownerId, AccountType accountType, AccountStatus status);
    
    boolean existsByIban(String iban);
}
