package com.hyperlens.convergeng.entity;

public enum VerificationStatus {
    PENDING("PENDING"),
    VERIFIED("VERIFIED"),
    USED("USED"),
    EXPIRED("EXPIRED");
    
    private final String value;
    
    VerificationStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public String toString() {
        return value;
    }
}

