package com.banking_transaction_service.repository;

import com.banking_transaction_service.entity.AccountRequest;
import com.banking_transaction_service.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRequestRepository extends JpaRepository<AccountRequest, Long> {
    
    List<AccountRequest> findByClientId(Long clientId);
    
    List<AccountRequest> findByStatus(RequestStatus status);
    
    List<AccountRequest> findByClientIdAndStatus(Long clientId, RequestStatus status);
}
