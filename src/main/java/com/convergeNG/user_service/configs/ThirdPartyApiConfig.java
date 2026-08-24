package com.convergeNG.user_service.configs;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "third-party.api")
public class ThirdPartyApiConfig {
    
    private String bvnValidationUrl;
    private String ninValidationUrl;
    private String addressValidationUrl;
    private String apiKey;
    private String secretKey;
    private int connectionTimeout = 30000; // 30 seconds
    private int readTimeout = 30000; // 30 seconds
    private boolean enableValidation = true;
    private String environment = "sandbox"; // sandbox, production
    
    // Getters and Setters
    public String getBvnValidationUrl() { return bvnValidationUrl; }
    public void setBvnValidationUrl(String bvnValidationUrl) { this.bvnValidationUrl = bvnValidationUrl; }
    
    public String getNinValidationUrl() { return ninValidationUrl; }
    public void setNinValidationUrl(String ninValidationUrl) { this.ninValidationUrl = ninValidationUrl; }
    
    public String getAddressValidationUrl() { return addressValidationUrl; }
    public void setAddressValidationUrl(String addressValidationUrl) { this.addressValidationUrl = addressValidationUrl; }
    
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    
    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    
    public int getConnectionTimeout() { return connectionTimeout; }
    public void setConnectionTimeout(int connectionTimeout) { this.connectionTimeout = connectionTimeout; }
    
    public int getReadTimeout() { return readTimeout; }
    public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
    
    public boolean isEnableValidation() { return enableValidation; }
    public void setEnableValidation(boolean enableValidation) { this.enableValidation = enableValidation; }
    
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }
}
