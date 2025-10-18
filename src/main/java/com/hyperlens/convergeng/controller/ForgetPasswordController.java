package com.hyperlens.convergeng.controller;

import com.hyperlens.convergeng.dto.*;
import com.hyperlens.convergeng.service.ForgetPasswordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/password")
@CrossOrigin(origins = "*")
public class ForgetPasswordController {
    
    @Autowired
    private ForgetPasswordService forgetPasswordService;
    
    @PostMapping("/forget")
    public ResponseEntity<ForgetPasswordResponse> forgetPassword(@Valid @RequestBody ForgetPasswordRequest request) {
        try {
            ForgetPasswordResponse response = forgetPasswordService.initiateForgetPassword(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ForgetPasswordResponse errorResponse = new ForgetPasswordResponse(
                false, "An error occurred: " + e.getMessage(), request.getEmail(), null, 0
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/verify-code")
    public ResponseEntity<VerifyCodeResponse> verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        try {
            VerifyCodeResponse response = forgetPasswordService.verifyCode(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            VerifyCodeResponse errorResponse = new VerifyCodeResponse(
                false, "An error occurred: " + e.getMessage(), request.getEmail(), false, null
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/reset")
    public ResponseEntity<ResetPasswordResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            // Validate password confirmation
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                ResetPasswordResponse errorResponse = new ResetPasswordResponse(
                    false, "Passwords do not match", request.getEmail(), null
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            ResetPasswordResponse response = forgetPasswordService.resetPassword(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ResetPasswordResponse errorResponse = new ResetPasswordResponse(
                false, "An error occurred: " + e.getMessage(), request.getEmail(), null
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/status/{email}")
    public ResponseEntity<Map<String, Object>> getPasswordResetStatus(@PathVariable String email) {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("email", email);
            status.put("canRequestReset", true);
            status.put("message", "Password reset is available");
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("email", email);
            error.put("error", "Failed to check status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
