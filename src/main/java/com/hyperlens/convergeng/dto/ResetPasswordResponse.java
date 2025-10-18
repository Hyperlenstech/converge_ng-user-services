package com.hyperlens.convergeng.dto;

import java.time.LocalDateTime;

public class ResetPasswordResponse {
    
    private boolean success;
    private String message;
    private String email;
    private LocalDateTime resetAt;
    
    // Constructors
    public ResetPasswordResponse() {}
    
    public ResetPasswordResponse(boolean success, String message, String email, LocalDateTime resetAt) {
        this.success = success;
        this.message = message;
        this.email = email;
        this.resetAt = resetAt;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDateTime getResetAt() { return resetAt; }
    public void setResetAt(LocalDateTime resetAt) { this.resetAt = resetAt; }
}

