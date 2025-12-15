package com.banking_auth_service.repository;

import com.banking_auth_service.entity.RefreshToken;
import com.banking_auth_service.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    
    Optional<RefreshToken> findByToken(String token);
    
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.userCredential = :userCredential")
    void revokeAllByUserCredential(UserCredential userCredential);
    
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.userCredential = :userCredential")
    void deleteAllByUserCredential(UserCredential userCredential);
}
