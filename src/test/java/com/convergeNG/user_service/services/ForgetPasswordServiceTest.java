package com.convergeNG.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.convergeNG.user_service.dto.ForgetPasswordRequest;
import com.convergeNG.user_service.dto.VerifyCodeRequest;
import com.convergeNG.user_service.dto.ResponseDTO.ForgetPasswordResponse;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.VerifyCodeResponse;
import com.convergeNG.user_service.entity.EmailVerificationCode;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.entity.enums.VerificationStatus;
import com.convergeNG.user_service.entity.enums.VerificationType;
import com.convergeNG.user_service.repositories.EmailVerificationCodeRepository;
import com.convergeNG.user_service.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class ForgetPasswordServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailVerificationCodeRepository emailVerificationCodeRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private ForgetPasswordService forgetPasswordService;

    @BeforeEach
    void setUp() {
        forgetPasswordService = new ForgetPasswordService();
        ReflectionTestUtils.setField(forgetPasswordService, "userRepository", userRepository);
        ReflectionTestUtils.setField(forgetPasswordService, "emailVerificationCodeRepository", emailVerificationCodeRepository);
        ReflectionTestUtils.setField(forgetPasswordService, "notificationService", notificationService);
        ReflectionTestUtils.setField(forgetPasswordService, "passwordEncoder", passwordEncoder);
    }

    @Test
    void resetRequestSendsVerificationCode() {
        ForgetPasswordRequest request = new ForgetPasswordRequest("jdoe@example.com");
        User user = new User();
        user.setEmail("jdoe@example.com");
        user.setFirst_name("John");
        user.setLast_name("Doe");

        when(userRepository.findByEmail("jdoe@example.com")).thenReturn(Optional.of(user));
        when(emailVerificationCodeRepository.countByEmailAndTypeAndCreatedAtAfter(
                eq("jdoe@example.com"), eq(VerificationType.FORGET_PASSWORD), any(LocalDateTime.class)))
                .thenReturn(0L);

        GenericResponse<ForgetPasswordResponse> result = forgetPasswordService.initiateForgetPassword(request);

        assertTrue(result.isSuccess());
        assertEquals(200, result.getStatus());
        assertEquals("Verification code sent to your email", result.getMessage());
        verify(notificationService).sendForgetPasswordEmail(eq("jdoe@example.com"), eq("John"), eq("Doe"), anyString());
    }

    @Test
    void validTokenReturnsVerifiedResponse() {
        VerifyCodeRequest request = new VerifyCodeRequest("jdoe@example.com", "123456");

        EmailVerificationCode code = new EmailVerificationCode(
                "jdoe@example.com", "123456", VerificationType.FORGET_PASSWORD);
        code.setStatus(VerificationStatus.PENDING);
        code.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        when(emailVerificationCodeRepository.findByEmailAndCodeAndTypeAndStatus(
                "jdoe@example.com", "123456", VerificationType.FORGET_PASSWORD, VerificationStatus.PENDING))
                .thenReturn(Optional.of(code));

        GenericResponse<VerifyCodeResponse> result = forgetPasswordService.verifyCode(request);

        assertTrue(result.isSuccess());
        assertEquals(200, result.getStatus());
        assertEquals("Verification code is valid", result.getMessage());
        assertTrue(result.getData().isVerified());
    }

    @Test
    void invalidTokenReturnsBadRequest() {
        VerifyCodeRequest request = new VerifyCodeRequest("jdoe@example.com", "999999");

        when(emailVerificationCodeRepository.findByEmailAndCodeAndTypeAndStatus(
                "jdoe@example.com", "999999", VerificationType.FORGET_PASSWORD, VerificationStatus.PENDING))
                .thenReturn(Optional.empty());

        GenericResponse<VerifyCodeResponse> result = forgetPasswordService.verifyCode(request);

        assertFalse(result.isSuccess());
        assertEquals(400, result.getStatus());
        assertEquals("Invalid verification code", result.getMessage());
    }

    @Test
    void expiredTokenReturnsBadRequest() {
        VerifyCodeRequest request = new VerifyCodeRequest("jdoe@example.com", "123456");

        EmailVerificationCode code = new EmailVerificationCode(
                "jdoe@example.com", "123456", VerificationType.FORGET_PASSWORD);
        code.setStatus(VerificationStatus.PENDING);
        code.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        when(emailVerificationCodeRepository.findByEmailAndCodeAndTypeAndStatus(
                "jdoe@example.com", "123456", VerificationType.FORGET_PASSWORD, VerificationStatus.PENDING))
                .thenReturn(Optional.of(code));

        GenericResponse<VerifyCodeResponse> result = forgetPasswordService.verifyCode(request);

        assertFalse(result.isSuccess());
        assertEquals(400, result.getStatus());
        assertEquals("Verification code has expired", result.getMessage());
    }
}
