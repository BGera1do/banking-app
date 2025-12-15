package com.banking_transaction_service.repository;

import com.banking_transaction_service.entity.CardRequest;
import com.banking_transaction_service.entity.CardType;
import com.banking_transaction_service.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRequestRepository extends JpaRepository<CardRequest, Long> {
    
    List<CardRequest> findByClientId(Long clientId);
    
    List<CardRequest> findByStatus(RequestStatus status);
    
    List<CardRequest> findByClientIdAndStatus(Long clientId, RequestStatus status);
    
    List<CardRequest> findByCardTypeAndStatus(CardType cardType, RequestStatus status);
}
