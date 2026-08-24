package com.convergeNG.user_service.entity.enums;

public enum VerificationType {
    FORGET_PASSWORD("FORGET_PASSWORD"),
    EMAIL_VERIFICATION("EMAIL_VERIFICATION"),
    PHONE_VERIFICATION("PHONE_VERIFICATION"),
    TWO_FACTOR_AUTH("TWO_FACTOR_AUTH");
    
    private final String value;
    
    VerificationType(String value) {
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

