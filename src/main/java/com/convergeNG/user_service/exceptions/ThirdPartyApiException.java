package com.convergeNG.user_service.exceptions;

public class ThirdPartyApiException extends RuntimeException {
    
    private String serviceName;
    private int statusCode;
    
    public ThirdPartyApiException(String message) {
        super(message);
    }
    
    public ThirdPartyApiException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ThirdPartyApiException(String message, String serviceName) {
        super(message);
        this.serviceName = serviceName;
    }
    
    public ThirdPartyApiException(String message, String serviceName, int statusCode) {
        super(message);
        this.serviceName = serviceName;
        this.statusCode = statusCode;
    }
    
    // Getters
    public String getServiceName() { return serviceName; }
    public int getStatusCode() { return statusCode; }
}
