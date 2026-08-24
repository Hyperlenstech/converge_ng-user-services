package com.convergeNG.user_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.convergeNG.user_service.configs.ThirdPartyApiConfig;
import com.convergeNG.user_service.dto.NinValidationRequest;
import com.convergeNG.user_service.dto.ResponseDTO.NinValidationResponse;

import java.util.HashMap;
import java.util.Map;

// FIXME: Refactor to use global response handler and OpenFeign client for third-party API calls
@Service
public class NinValidationService {

    private static final Logger logger = LoggerFactory.getLogger(NinValidationService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ThirdPartyApiConfig apiConfig;

    public NinValidationResponse validateNin(NinValidationRequest request) {
        if (!apiConfig.isEnableValidation()) {
            logger.info("NIN validation is disabled, returning mock validation");
            return createMockNinValidationResponse(request);
        }

        try {
            // Prepare request headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiConfig.getApiKey());
            headers.set("X-API-Secret", apiConfig.getSecretKey());

            // Prepare request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("nin", request.getNin());
            requestBody.put("firstName", request.getFirstName());
            requestBody.put("lastName", request.getLastName());
            requestBody.put("phone", request.getPhone());
            requestBody.put("environment", apiConfig.getEnvironment());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            logger.info("Calling NIN validation API for NIN: {}", request.getNin());

            // Make API call
            ResponseEntity<Map> response = restTemplate.exchange(
                    apiConfig.getNinValidationUrl(),
                    HttpMethod.POST,
                    entity,
                    Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return processNinValidationResponse(response.getBody(), request);
            } else {
                logger.error("NIN validation API returned unexpected status: {}", response.getStatusCode());
                return new NinValidationResponse(false, "NIN validation service unavailable", "ERROR");
            }

        } catch (RestClientException e) {
            logger.error("Error calling NIN validation API: {}", e.getMessage(), e);
            throw new com.convergeNG.user_service.exceptions.ThirdPartyApiException(
                    "NIN validation service error: " + e.getMessage(), "NIN_VALIDATION_SERVICE", 503);
        } catch (Exception e) {
            logger.error("Unexpected error during NIN validation: {}", e.getMessage(), e);
            throw new com.convergeNG.user_service.exceptions.ThirdPartyApiException(
                    "NIN validation processing error: " + e.getMessage(), "NIN_VALIDATION_SERVICE", 500);
        }
    }

    private NinValidationResponse processNinValidationResponse(Map<String, Object> responseBody,
            NinValidationRequest request) {
        try {
            // Parse response from third-party API
            String status = (String) responseBody.get("status");
            String message = (String) responseBody.get("message");
            Boolean isValid = (Boolean) responseBody.get("valid");

            if (isValid != null && isValid) {
                // Extract additional data from API response
                Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                String firstName = data != null ? (String) data.get("firstName") : request.getFirstName();
                String lastName = data != null ? (String) data.get("lastName") : request.getLastName();
                String middleName = data != null ? (String) data.get("middleName") : null;
                String phone = data != null ? (String) data.get("phone") : request.getPhone();
                String dateOfBirth = data != null ? (String) data.get("dateOfBirth") : null;
                String gender = data != null ? (String) data.get("gender") : null;
                String stateOfOrigin = data != null ? (String) data.get("stateOfOrigin") : null;
                String lgaOfOrigin = data != null ? (String) data.get("lgaOfOrigin") : null;

                return new NinValidationResponse(true, message != null ? message : "NIN validated successfully",
                        status != null ? status : "SUCCESS",
                        request.getNin(), firstName, lastName, middleName,
                        phone, dateOfBirth, gender, stateOfOrigin, lgaOfOrigin);
            } else {
                return new NinValidationResponse(false, message != null ? message : "NIN validation failed",
                        status != null ? status : "FAILED");
            }
        } catch (Exception e) {
            logger.error("Error processing NIN validation response: {}", e.getMessage(), e);
            return new NinValidationResponse(false, "Error processing NIN validation response", "ERROR");
        }
    }

    private NinValidationResponse createMockNinValidationResponse(NinValidationRequest request) {
        // Mock response for testing/development
        return new NinValidationResponse(true, "Mock NIN validation successful", "SUCCESS",
                request.getNin(), request.getFirstName(), request.getLastName(),
                "Middle", request.getPhone(), "1990-01-01", "M", "Lagos", "Ikeja");
    }
}
