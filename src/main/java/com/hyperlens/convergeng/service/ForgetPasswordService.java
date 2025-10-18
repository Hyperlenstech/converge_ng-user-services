package com.hyperlens.convergeng.service;

import com.hyperlens.convergeng.dto.*;
import com.hyperlens.convergeng.entity.EmailVerificationCode;
import com.hyperlens.convergeng.entity.User;
import com.hyperlens.convergeng.entity.VerificationStatus;
import com.hyperlens.convergeng.entity.VerificationType;
import com.hyperlens.convergeng.repository.EmailVerificationCodeRepository;
import com.hyperlens.convergeng.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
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
    
    public ForgetPasswordResponse initiateForgetPassword(ForgetPasswordRequest request) {
        try {
            logger.info("Initiating forget password for email: {}", request.getEmail());
            
            // Check if user exists
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
            if (userOpt.isEmpty()) {
                logger.warn("Forget password requested for non-existent email: {}", request.getEmail());
                return new ForgetPasswordResponse(false, "Email not found", request.getEmail(), null, 0);
            }
            
            User user = userOpt.get();
            
            // Check rate limiting (max 3 requests per hour)
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            long recentRequests = emailVerificationCodeRepository.countByEmailAndTypeAndCreatedAtAfter(
                request.getEmail(), VerificationType.FORGET_PASSWORD, oneHourAgo
            );
            
            if (recentRequests >= 3) {
                logger.warn("Rate limit exceeded for forget password requests: {}", request.getEmail());
                return new ForgetPasswordResponse(false, "Too many requests. Please try again later.", request.getEmail(), null, 0);
            }
            
            // Invalidate existing codes for this email
            emailVerificationCodeRepository.updateStatusByEmailAndType(
                request.getEmail(), VerificationType.FORGET_PASSWORD, VerificationStatus.EXPIRED
            );
            
            // Generate new verification code
            String verificationCode = generateVerificationCode();
            
            // Save verification code
            EmailVerificationCode emailCode = new EmailVerificationCode(
                request.getEmail(), verificationCode, VerificationType.FORGET_PASSWORD
            );
            emailVerificationCodeRepository.save(emailCode);
            
            // Send email notification
            notificationService.sendForgetPasswordEmail(
                request.getEmail(), user.getFirstName(), user.getLastName(), verificationCode
            );
            
            logger.info("Forget password code generated and email sent for: {}", request.getEmail());
            
            return new ForgetPasswordResponse(
                true, 
                "Verification code sent to your email", 
                request.getEmail(), 
                LocalDateTime.now(), 
                15
            );
            
        } catch (Exception e) {
            logger.error("Error initiating forget password for {}: {}", request.getEmail(), e.getMessage(), e);
            return new ForgetPasswordResponse(false, "Failed to send verification code", request.getEmail(), null, 0);
        }
    }
    
    public VerifyCodeResponse verifyCode(VerifyCodeRequest request) {
        try {
            logger.info("Verifying code for email: {}", request.getEmail());
            
            // Find verification code
            Optional<EmailVerificationCode> codeOpt = emailVerificationCodeRepository.findByEmailAndCodeAndTypeAndStatus(
                request.getEmail(), request.getCode(), VerificationType.FORGET_PASSWORD, VerificationStatus.PENDING
            );
            
            if (codeOpt.isEmpty()) {
                logger.warn("Invalid verification code for email: {}", request.getEmail());
                return new VerifyCodeResponse(false, "Invalid verification code", request.getEmail(), false, null);
            }
            
            EmailVerificationCode emailCode = codeOpt.get();
            
            // Check if code is expired
            if (emailCode.isExpired()) {
                logger.warn("Expired verification code for email: {}", request.getEmail());
                emailCode.setStatus(VerificationStatus.EXPIRED);
                emailVerificationCodeRepository.save(emailCode);
                return new VerifyCodeResponse(false, "Verification code has expired", request.getEmail(), false, null);
            }
            
            // Mark code as verified
            emailCode.setStatus(VerificationStatus.VERIFIED);
            emailVerificationCodeRepository.save(emailCode);
            
            logger.info("Verification code verified successfully for: {}", request.getEmail());
            
            return new VerifyCodeResponse(
                true, 
                "Verification code is valid", 
                request.getEmail(), 
                true, 
                LocalDateTime.now()
            );
            
        } catch (Exception e) {
            logger.error("Error verifying code for {}: {}", request.getEmail(), e.getMessage(), e);
            return new VerifyCodeResponse(false, "Failed to verify code", request.getEmail(), false, null);
        }
    }
    
    public ResetPasswordResponse resetPassword(ResetPasswordRequest request) {
        try {
            logger.info("Resetting password for email: {}", request.getEmail());
            
            // Validate password confirmation
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                return new ResetPasswordResponse(false, "Passwords do not match", request.getEmail(), null);
            }
            
            // Verify the code first
            VerifyCodeResponse verifyResponse = verifyCode(new VerifyCodeRequest(request.getEmail(), request.getCode()));
            if (!verifyResponse.isSuccess() || !verifyResponse.isVerified()) {
                return new ResetPasswordResponse(false, "Invalid or expired verification code", request.getEmail(), null);
            }
            
            // Find user
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
            if (userOpt.isEmpty()) {
                return new ResetPasswordResponse(false, "User not found", request.getEmail(), null);
            }
            
            User user = userOpt.get();
            
            // Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);
            
            // Mark all verification codes for this email as used
            emailVerificationCodeRepository.updateStatusByEmailAndType(
                request.getEmail(), VerificationType.FORGET_PASSWORD, VerificationStatus.USED
            );
            
            logger.info("Password reset successfully for: {}", request.getEmail());
            
            return new ResetPasswordResponse(
                true, 
                "Password reset successfully", 
                request.getEmail(), 
                LocalDateTime.now()
            );
            
        } catch (Exception e) {
            logger.error("Error resetting password for {}: {}", request.getEmail(), e.getMessage(), e);
            return new ResetPasswordResponse(false, "Failed to reset password", request.getEmail(), null);
        }
    }
    
    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // 6-digit code
        return String.valueOf(code);
    }
}

