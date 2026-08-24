package com.convergeNG.user_service;

import com.convergeNG.user_service.controllers.ForgetPasswordController;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ForgetPasswordRequest;
import com.convergeNG.user_service.dto.ResetPasswordRequest;
import com.convergeNG.user_service.dto.VerifyCodeRequest;
import com.convergeNG.user_service.services.ForgetPasswordService;
import com.convergeNG.user_service.exceptions.ThirdPartyApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ForgetPasswordController.class)
public class ForgetPasswordControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ForgetPasswordService forgetPasswordService;

    @Test
    void forgetPassword_whenEmailMissing_thenReturnsValidationError() throws Exception {
        String payload = "{\n" +
                "  \"email\": \"\"\n" +
                "}";

        mockMvc.perform(post("/auth/password/forget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.email").exists());
    }

    @Test
    void verifyCode_whenInvalidCode_thenReturnsValidationError() throws Exception {
        String payload = "{\n" +
                "  \"email\": \"john.doe@example.com\",\n" +
                "  \"code\": \"12ab\"\n" +
                "}";

        mockMvc.perform(post("/auth/password/verify-code")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.code").exists());
    }

    @Test
    void resetPassword_whenPasswordsMismatch_thenReturnsValidationError() throws Exception {
        String payload = "{\n" +
                "  \"email\": \"john.doe@example.com\",\n" +
                "  \"code\": \"123456\",\n" +
                "  \"newPassword\": \"abc123\",\n" +
                "  \"confirmPassword\": \"different\"\n" +
                "}";

        mockMvc.perform(post("/auth/password/reset")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void forgetPassword_whenThirdPartyThrows_thenReturnsServiceUnavailable() throws Exception {
        // Mock the service to throw ThirdPartyApiException
        when(forgetPasswordService.initiateForgetPassword(any(ForgetPasswordRequest.class)))
                .thenThrow(new ThirdPartyApiException("otp-service", 502, "Upstream failure"));

        String payload = "{\n" +
                "  \"email\": \"john.doe@example.com\"\n" +
                "}";

        mockMvc.perform(post("/auth/password/forget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Upstream failure"))
                .andExpect(jsonPath("$.data.serviceName").value("otp-service"))
                .andExpect(jsonPath("$.data.statusCode").value(502));
    }
}
