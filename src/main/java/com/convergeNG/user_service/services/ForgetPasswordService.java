package com.convergeNG.user_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.convergeNG.user_service.dto.ForgetPasswordRequest;
import com.convergeNG.user_service.dto.ResetPasswordRequest;
import com.convergeNG.user_service.dto.VerifyCodeRequest;
import com.convergeNG.user_service.dto.ResponseDTO.ForgetPasswordResponse;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.ResetPasswordResponse;
import com.convergeNG.user_service.dto.ResponseDTO.VerifyCodeResponse;
import com.convergeNG.user_service.entity.EmailVerificationCode;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.entity.enums.VerificationStatus;
import com.convergeNG.user_service.entity.enums.VerificationType;
import com.convergeNG.user_service.repositories.EmailVerificationCodeRepository;
import com.convergeNG.user_service.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ForgetPasswordService {

    private static final Logger logger = LoggerFactory.getLogger(ForgetPasswordService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailVerificationCodeRepository emailVerificationCodeRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public GenericResponse<ForgetPasswordResponse> initiateForgetPassword(ForgetPasswordRequest request) {
        try {

            // Check if user exists
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
            if (userOpt.isEmpty()) {
                logger.warn("Forget password requested for non-existent email: {}", request.getEmail());
                return GenericResponse.<ForgetPasswordResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Email not found")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            User user = userOpt.get();

            // Check rate limiting (max 3 requests per hour)
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            long recentRequests = emailVerificationCodeRepository.countByEmailAndTypeAndCreatedAtAfter(
                    request.getEmail(), VerificationType.FORGET_PASSWORD, oneHourAgo);

            if (recentRequests >= 3) {
                logger.warn("Rate limit exceeded for forget password requests: {}", request.getEmail());
                return GenericResponse.<ForgetPasswordResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Too many requests. Please try again later.")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            // Invalidate existing codes for this email
            emailVerificationCodeRepository.updateStatusByEmailAndType(
                    request.getEmail(), VerificationType.FORGET_PASSWORD, VerificationStatus.EXPIRED);

            // Generate new verification code
            String verificationCode = generateVerificationCode();

            // Save verification code
            EmailVerificationCode emailCode = new EmailVerificationCode(
                    request.getEmail(), verificationCode, VerificationType.FORGET_PASSWORD);
            emailVerificationCodeRepository.save(emailCode);

            // Send email notification
            notificationService.sendForgetPasswordEmail(
                    request.getEmail(), user.getFirst_name(), user.getLast_name(), verificationCode);

            ForgetPasswordResponse responseData = new ForgetPasswordResponse(request.getEmail(),
                    LocalDateTime.now(), 15);

            return GenericResponse.<ForgetPasswordResponse>builder()
                    .success(true)
                    .message("Verification code sent to your email")
                    .data(responseData)
                    .timestamp(Instant.now())
                    .status(200)
                    .build();

        } catch (Exception e) {
            logger.error("Error initiating forget password for {}: {}", request.getEmail(), e.getMessage(), e);
            return GenericResponse.<ForgetPasswordResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<VerifyCodeResponse> verifyCode(VerifyCodeRequest request) {
        try {
            // Find verification code
            Optional<EmailVerificationCode> codeOpt = emailVerificationCodeRepository
                    .findByEmailAndCodeAndTypeAndStatus(
                            request.getEmail(), request.getCode(), VerificationType.FORGET_PASSWORD,
                            VerificationStatus.PENDING);

            if (codeOpt.isEmpty()) {
                return GenericResponse.<VerifyCodeResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Invalid verification code")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            EmailVerificationCode emailCode = codeOpt.get();

            // Check if code is expired
            if (emailCode.isExpired()) {
                return GenericResponse.<VerifyCodeResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Verification code has expired")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            // Mark code as verified
            emailCode.setStatus(VerificationStatus.VERIFIED);
            emailVerificationCodeRepository.save(emailCode);

            VerifyCodeResponse responseData = new VerifyCodeResponse(
                    request.getEmail(),
                    true,
                    LocalDateTime.now());

            return GenericResponse.<VerifyCodeResponse>builder()
                    .success(true)
                    .message("Verification code is valid")
                    .data(responseData)
                    .timestamp(Instant.now())
                    .status(200)
                    .build();

        } catch (Exception e) {
            logger.error("Error verifying code for {}: {}", request.getEmail(), e.getMessage(), e);
            return GenericResponse.<VerifyCodeResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<ResetPasswordResponse> resetPassword(ResetPasswordRequest request) {
        try {
            // Validate password confirmation
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                return GenericResponse.<ResetPasswordResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Passwords do not match")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            // Verify the code first
            // FIXME: Need more clearity
            // VerifyCodeResponse verifyResponse = verifyCode(
            // new VerifyCodeRequest(request.getEmail(), request.getCode()));
            // if (!verifyResponse.isSuccess() || !verifyResponse.isVerified()) {
            // return new ResetPasswordResponse(false, "Invalid or expired verification
            // code", request.getEmail(),
            // null);
            // return GenericResponse.<ResetPasswordResponse>builder()
            // .success(false)
            // .data(null)
            // .message("Passwords do not match")
            // .timestamp(Instant.now())
            // .status(400)
            // .build();
            // }

            // Find user
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
            if (userOpt.isEmpty()) {
                return GenericResponse.<ResetPasswordResponse>builder()
                        .success(false)
                        .data(null)
                        .message("User not found")
                        .timestamp(Instant.now())
                        .status(404)
                        .build();
            }

            User user = userOpt.get();

            // Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);

            // Mark all verification codes for this email as used
            emailVerificationCodeRepository.updateStatusByEmailAndType(
                    request.getEmail(), VerificationType.FORGET_PASSWORD, VerificationStatus.USED);

            ResetPasswordResponse responseData = new ResetPasswordResponse(
                    request.getEmail(),
                    LocalDateTime.now());

            return GenericResponse.<ResetPasswordResponse>builder()
                    .success(true)
                    .message("Password reset successfully")
                    .data(responseData)
                    .timestamp(Instant.now())
                    .status(200)
                    .build();

        } catch (Exception e) {
            logger.error("Error resetting password for {}: {}", request.getEmail(), e.getMessage(), e);
            return GenericResponse.<ResetPasswordResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Interner server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();

        }
    }

    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // 6-digit code
        return String.valueOf(code);
    }
}
