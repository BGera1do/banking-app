package com.banking_transaction_service.repository;

import com.banking_transaction_service.entity.Card;
import com.banking_transaction_service.entity.CardStatus;
import com.banking_transaction_service.entity.CardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    
    Optional<Card> findByCardNumber(String cardNumber);
    
    List<Card> findByOwnerId(Long ownerId);
    
    List<Card> findByOwnerIdAndStatus(Long ownerId, CardStatus status);
    
    Optional<Card> findByAccountId(Long accountId);
    
    boolean existsByAccountId(Long accountId);
    
    boolean existsByCardNumber(String cardNumber);
}
