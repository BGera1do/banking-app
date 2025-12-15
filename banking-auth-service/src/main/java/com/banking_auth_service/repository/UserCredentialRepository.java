package com.banking_auth_service.repository;

import com.banking_auth_service.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCredentialRepository extends JpaRepository<UserCredential, Long> {
    
    Optional<UserCredential> findByUsername(String username);
    
    Optional<UserCredential> findByEmail(String email);
    
    Optional<UserCredential> findByUserId(Long userId);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
}
