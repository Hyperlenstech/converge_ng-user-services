package com.convergeNG.user_service.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.convergeNG.user_service.entity.EmailVerificationCode;
import com.convergeNG.user_service.entity.enums.VerificationStatus;
import com.convergeNG.user_service.entity.enums.VerificationType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, Long> {
    
    Optional<EmailVerificationCode> findByEmailAndCodeAndTypeAndStatus(
        String email, String code, VerificationType type, VerificationStatus status
    );
    
    List<EmailVerificationCode> findByEmailAndTypeAndStatus(
        String email, VerificationType type, VerificationStatus status
    );
    
    Optional<EmailVerificationCode> findFirstByEmailAndTypeAndStatusOrderByCreatedAtDesc(
        String email, VerificationType type, VerificationStatus status
    );
    
    @Modifying
    @Query("UPDATE EmailVerificationCode e SET e.status = :status WHERE e.email = :email AND e.type = :type")
    void updateStatusByEmailAndType(@Param("email") String email, 
                                   @Param("type") VerificationType type, 
                                   @Param("status") VerificationStatus status);
    
    @Modifying
    @Query("DELETE FROM EmailVerificationCode e WHERE e.expiresAt < :expiryTime")
    void deleteExpiredCodes(@Param("expiryTime") LocalDateTime expiryTime);
    
    @Modifying
    @Query("DELETE FROM EmailVerificationCode e WHERE e.email = :email AND e.type = :type AND e.status = :status")
    void deleteByEmailAndTypeAndStatus(@Param("email") String email, 
                                      @Param("type") VerificationType type, 
                                      @Param("status") VerificationStatus status);
    
    boolean existsByEmailAndTypeAndStatus(String email, VerificationType type, VerificationStatus status);
    
    long countByEmailAndTypeAndCreatedAtAfter(String email, VerificationType type, LocalDateTime after);
}

