package com.hyperlens.convergeng.dto;

import java.time.LocalDateTime;

public class ForgetPasswordResponse {
    
    private boolean success;
    private String message;
    private String email;
    private LocalDateTime sentAt;
    private int expiryMinutes;
    
    // Constructors
    public ForgetPasswordResponse() {}
    
    public ForgetPasswordResponse(boolean success, String message, String email, LocalDateTime sentAt, int expiryMinutes) {
        this.success = success;
        this.message = message;
        this.email = email;
        this.sentAt = sentAt;
        this.expiryMinutes = expiryMinutes;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    
    public int getExpiryMinutes() { return expiryMinutes; }
    public void setExpiryMinutes(int expiryMinutes) { this.expiryMinutes = expiryMinutes; }
}

