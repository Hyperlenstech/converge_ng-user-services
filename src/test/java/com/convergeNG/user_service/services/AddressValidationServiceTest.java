package com.convergeNG.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.convergeNG.user_service.configs.ThirdPartyApiConfig;
import com.convergeNG.user_service.dto.AddressValidationRequest;
import com.convergeNG.user_service.dto.ResponseDTO.ValidationResponse;
import com.convergeNG.user_service.exceptions.ThirdPartyApiException;

@ExtendWith(MockitoExtension.class)
class AddressValidationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ThirdPartyApiConfig apiConfig;

    private AddressValidationService service;

    @BeforeEach
    void setUp() {
        service = new AddressValidationService();
        org.springframework.test.util.ReflectionTestUtils.setField(service, "restTemplate", restTemplate);
        org.springframework.test.util.ReflectionTestUtils.setField(service, "apiConfig", apiConfig);
    }

    @Test
    void validateAddressThrowsThirdPartyApiExceptionWhenRestClientFails() {
        AddressValidationRequest req = new AddressValidationRequest();
        req.setAddress("123 Main St");
        when(apiConfig.isEnableValidation()).thenReturn(true);
        when(apiConfig.getAddressValidationUrl()).thenReturn("https://api.example.com/address");

        when(restTemplate.exchange(anyString(), any(), any(), eq(java.util.Map.class))).thenThrow(new RestClientException("Down"));

        assertThrows(ThirdPartyApiException.class, () -> service.validateAddress(req));
    }

    @Test
    void validateAddressReturnsMockWhenDisabled() {
        AddressValidationRequest req = new AddressValidationRequest();
        req.setAddress("123 Main St");
        req.setState("Lagos");
        req.setLga("Ikeja");
        req.setCountry("Nigeria");

        when(apiConfig.isEnableValidation()).thenReturn(false);

        ValidationResponse res = service.validateAddress(req);

        assertTrue(res.isValid());
        assertEquals("Mock address validation successful", res.getMessage());
    }
}