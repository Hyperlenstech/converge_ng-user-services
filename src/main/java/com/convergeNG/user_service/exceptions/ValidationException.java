package com.convergeNG.user_service.exceptions;

public class ValidationException extends RuntimeException {
    
    private String validationType;
    private String field;
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ValidationException(String message, String validationType) {
        super(message);
        this.validationType = validationType;
    }
    
    public ValidationException(String message, String validationType, String field) {
        super(message);
        this.validationType = validationType;
        this.field = field;
    }
    
    // Getters
    public String getValidationType() { return validationType; }
    public String getField() { return field; }
}
