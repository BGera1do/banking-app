package com.banking_transaction_service.repository;

import com.banking_transaction_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByAccountId(Long accountId);
    
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);
    
    @Query("SELECT t FROM Transaction t WHERE t.account.ownerId = :ownerId ORDER BY t.createdAt DESC")
    List<Transaction> findByOwnerId(Long ownerId);
    
    List<Transaction> findBySourceIbanOrDestinationIban(String sourceIban, String destinationIban);
}
