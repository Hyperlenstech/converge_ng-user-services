package com.hyperlens.convergeng.dto;

import java.time.LocalDateTime;

public class VerifyCodeResponse {
    
    private boolean success;
    private String message;
    private String email;
    private boolean verified;
    private LocalDateTime verifiedAt;
    
    // Constructors
    public VerifyCodeResponse() {}
    
    public VerifyCodeResponse(boolean success, String message, String email, boolean verified, LocalDateTime verifiedAt) {
        this.success = success;
        this.message = message;
        this.email = email;
        this.verified = verified;
        this.verifiedAt = verifiedAt;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    
    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }
}

