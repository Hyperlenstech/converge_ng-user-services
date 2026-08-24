package com.convergeNG.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.convergeNG.user_service.configs.ThirdPartyApiConfig;
import com.convergeNG.user_service.dto.NinValidationRequest;
import com.convergeNG.user_service.exceptions.ThirdPartyApiException;
import com.convergeNG.user_service.dto.ResponseDTO.NinValidationResponse;

@ExtendWith(MockitoExtension.class)
class NinValidationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ThirdPartyApiConfig apiConfig;

    private NinValidationService service;

    @BeforeEach
    void setUp() {
        service = new NinValidationService();
        org.springframework.test.util.ReflectionTestUtils.setField(service, "restTemplate", restTemplate);
        org.springframework.test.util.ReflectionTestUtils.setField(service, "apiConfig", apiConfig);
    }

    @Test
    void validateNinThrowsThirdPartyApiExceptionWhenRestClientFails() {
        NinValidationRequest req = new NinValidationRequest();
        req.setNin("12345678901");
        when(apiConfig.isEnableValidation()).thenReturn(true);
        when(apiConfig.getNinValidationUrl()).thenReturn("https://api.example.com/nin");

        when(restTemplate.exchange(anyString(), any(), any(), eq(Map.class))).thenThrow(new RestClientException("Down"));

        assertThrows(ThirdPartyApiException.class, () -> service.validateNin(req));
    }

    @Test
    void validateNinReturnsMockWhenDisabled() {
        NinValidationRequest req = new NinValidationRequest();
        req.setNin("12345678901");
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setPhone("08012345678");

        when(apiConfig.isEnableValidation()).thenReturn(false);

        NinValidationResponse res = service.validateNin(req);

        assertTrue(res.isValid());
        assertEquals("Mock NIN validation successful", res.getMessage());
    }
}