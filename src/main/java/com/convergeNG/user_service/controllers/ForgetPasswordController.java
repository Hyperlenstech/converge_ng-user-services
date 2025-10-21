package com.convergeNG.user_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.convergeNG.user_service.dto.ForgetPasswordRequest;
import com.convergeNG.user_service.dto.ResetPasswordRequest;
import com.convergeNG.user_service.dto.VerifyCodeRequest;
import com.convergeNG.user_service.dto.ResponseDTO.ForgetPasswordResponse;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.ResetPasswordResponse;
import com.convergeNG.user_service.dto.ResponseDTO.VerifyCodeResponse;
import com.convergeNG.user_service.services.ForgetPasswordService;

import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth/password")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ForgetPasswordController {

    @Autowired
    private ForgetPasswordService forgetPasswordService;

    @PostMapping("/forget")
    public ResponseEntity<GenericResponse<ForgetPasswordResponse>> forgetPassword(
            @Validated @RequestBody ForgetPasswordRequest dto) {
        GenericResponse<ForgetPasswordResponse> response = forgetPasswordService.initiateForgetPassword(dto);

        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/verify-code")
    public ResponseEntity<GenericResponse<VerifyCodeResponse>> verifyCode(
            @Validated @RequestBody VerifyCodeRequest dto) {
        GenericResponse<VerifyCodeResponse> response = forgetPasswordService.verifyCode(dto);

        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/reset")
    public ResponseEntity<GenericResponse<ResetPasswordResponse>> resetPassword(
            @Validated @RequestBody ResetPasswordRequest dto) {

        GenericResponse<ResetPasswordResponse> response = forgetPasswordService.resetPassword(dto);

        return ResponseEntity.status(response.getStatus()).body(response);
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
