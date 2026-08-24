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
import com.convergeNG.user_service.dto.BvnValidationRequest;
import com.convergeNG.user_service.dto.ResponseDTO.BvnValidationResponse;
import com.convergeNG.user_service.exceptions.ThirdPartyApiException;

@ExtendWith(MockitoExtension.class)
class BvnValidationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ThirdPartyApiConfig apiConfig;

    private BvnValidationService service;

    @BeforeEach
    void setUp() {
        service = new BvnValidationService();
        org.springframework.test.util.ReflectionTestUtils.setField(service, "restTemplate", restTemplate);
        org.springframework.test.util.ReflectionTestUtils.setField(service, "apiConfig", apiConfig);
    }

    @Test
    void validateBvnThrowsThirdPartyApiExceptionWhenRestClientFails() {
        BvnValidationRequest req = new BvnValidationRequest();
        req.setBvn("12345678901");
        when(apiConfig.isEnableValidation()).thenReturn(true);
        when(apiConfig.getBvnValidationUrl()).thenReturn("https://api.example.com/bvn");

        when(restTemplate.exchange(anyString(), any(), any(), eq(java.util.Map.class))).thenThrow(new RestClientException("Down"));

        assertThrows(ThirdPartyApiException.class, () -> service.validateBvn(req));
    }

    @Test
    void validateBvnReturnsMockWhenDisabled() {
        BvnValidationRequest req = new BvnValidationRequest();
        req.setBvn("12345678901");
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setPhone("08012345678");

        when(apiConfig.isEnableValidation()).thenReturn(false);

        BvnValidationResponse res = service.validateBvn(req);

        assertTrue(res.isValid());
        assertEquals("Mock BVN validation successful", res.getMessage());
    }
}