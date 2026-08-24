package com.convergeNG.user_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.convergeNG.user_service.configs.ThirdPartyApiConfig;
import com.convergeNG.user_service.dto.AddressValidationRequest;
import com.convergeNG.user_service.dto.ResponseDTO.ValidationResponse;

import java.util.HashMap;
import java.util.Map;

// FIXME: Refactor to use global response handler and OpenFeign client for third-party API calls
@Service
public class AddressValidationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AddressValidationService.class);
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ThirdPartyApiConfig apiConfig;
    
    public ValidationResponse validateAddress(AddressValidationRequest request) {
        if (!apiConfig.isEnableValidation()) {
            logger.info("Address validation is disabled, returning mock validation");
            return createMockAddressValidationResponse(request);
        }
        
        try {
            // Prepare request headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiConfig.getApiKey());
            headers.set("X-API-Secret", apiConfig.getSecretKey());
            
            // Prepare request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("address", request.getAddress());
            requestBody.put("state", request.getState());
            requestBody.put("lga", request.getLga());
            requestBody.put("country", request.getCountry());
            requestBody.put("postalCode", request.getPostalCode());
            requestBody.put("environment", apiConfig.getEnvironment());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            logger.info("Calling address validation API for address: {}", request.getAddress());
            
            // Make API call
            ResponseEntity<Map> response = restTemplate.exchange(
                apiConfig.getAddressValidationUrl(),
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return processAddressValidationResponse(response.getBody(), request);
            } else {
                logger.error("Address validation API returned unexpected status: {}", response.getStatusCode());
                return new ValidationResponse(false, "Address validation service unavailable", "ERROR");
            }
            
        } catch (RestClientException e) {
            logger.error("Error calling address validation API: {}", e.getMessage(), e);
            throw new com.convergeNG.user_service.exceptions.ThirdPartyApiException(
                    "Address validation service error: " + e.getMessage(), "ADDRESS_VALIDATION_SERVICE", 503);
        } catch (Exception e) {
            logger.error("Unexpected error during address validation: {}", e.getMessage(), e);
            throw new com.convergeNG.user_service.exceptions.ThirdPartyApiException(
                    "Address validation processing error: " + e.getMessage(), "ADDRESS_VALIDATION_SERVICE", 500);
        }
    }
    
    private ValidationResponse processAddressValidationResponse(Map<String, Object> responseBody, AddressValidationRequest request) {
        try {
            // Parse response from third-party API
            String status = (String) responseBody.get("status");
            String message = (String) responseBody.get("message");
            Boolean isValid = (Boolean) responseBody.get("valid");
            
            if (isValid != null && isValid) {
                // Extract additional validation data
                Map<String, Object> validationData = new HashMap<>();
                validationData.put("validatedAddress", responseBody.get("data"));
                validationData.put("coordinates", responseBody.get("coordinates"));
                validationData.put("verificationScore", responseBody.get("score"));
                
                return new ValidationResponse(true, message != null ? message : "Address validated successfully", 
                                           status != null ? status : "SUCCESS", validationData);
            } else {
                return new ValidationResponse(false, message != null ? message : "Address validation failed", 
                                           status != null ? status : "FAILED");
            }
        } catch (Exception e) {
            logger.error("Error processing address validation response: {}", e.getMessage(), e);
            return new ValidationResponse(false, "Error processing address validation response", "ERROR");
        }
    }
    
    private ValidationResponse createMockAddressValidationResponse(AddressValidationRequest request) {
        // Mock response for testing/development
        Map<String, Object> mockData = new HashMap<>();
        mockData.put("validatedAddress", request.getAddress());
        mockData.put("coordinates", Map.of("lat", 6.5244, "lng", 3.3792));
        mockData.put("verificationScore", 95);
        
        return new ValidationResponse(true, "Mock address validation successful", "SUCCESS", mockData);
    }
}
