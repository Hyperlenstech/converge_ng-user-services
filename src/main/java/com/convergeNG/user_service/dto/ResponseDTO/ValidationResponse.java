package com.convergeNG.user_service.dto.ResponseDTO;

import java.time.LocalDateTime;

// FIXME: Use Lombok to reduce boilerplate code
public class ValidationResponse {
    
    private boolean isValid;
    private String message;
    private String status;
    private LocalDateTime validatedAt;
    private Object validationData; // For additional data from third-party API
    
    // Constructors
    public ValidationResponse() {}
    
    public ValidationResponse(boolean isValid, String message, String status) {
        this.isValid = isValid;
        this.message = message;
        this.status = status;
        this.validatedAt = LocalDateTime.now();
    }
    
    public ValidationResponse(boolean isValid, String message, String status, Object validationData) {
        this.isValid = isValid;
        this.message = message;
        this.status = status;
        this.validationData = validationData;
        this.validatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public boolean isValid() { return isValid; }
    public void setValid(boolean valid) { isValid = valid; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    
    public Object getValidationData() { return validationData; }
    public void setValidationData(Object validationData) { this.validationData = validationData; }
}
