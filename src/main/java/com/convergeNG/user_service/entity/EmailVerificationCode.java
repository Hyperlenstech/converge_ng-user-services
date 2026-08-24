package com.convergeNG.user_service.entity;

import jakarta.validation.constraints.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import com.convergeNG.user_service.entity.enums.VerificationStatus;
import com.convergeNG.user_service.entity.enums.VerificationType;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "email_verification_codes")
public class EmailVerificationCode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(max = 100)
    @Email
    private String email;
    
    @NotBlank
    @Size(max = 10)
    private String code;
    
    @Enumerated(EnumType.STRING)
    private VerificationType type; // FORGET_PASSWORD, EMAIL_VERIFICATION, etc.
    
    @Enumerated(EnumType.STRING)
    private VerificationStatus status = VerificationStatus.PENDING;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    private LocalDateTime expiresAt;
    
    private LocalDateTime usedAt;
    
    private String userAgent;
    
    private String ipAddress;
    
    public EmailVerificationCode(String email, String code, VerificationType type) {
        this.email = email;
        this.code = code;
        this.type = type;
        this.expiresAt = LocalDateTime.now().plusMinutes(15); // 15 minutes expiry
    }
    
    // Helper methods
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }
    
    public boolean isUsed() {
        return this.status == VerificationStatus.USED;
    }
    
    public void markAsUsed() {
        this.status = VerificationStatus.USED;
        this.usedAt = LocalDateTime.now();
    }
}

