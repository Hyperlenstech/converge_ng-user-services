package com.convergeNG.user_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.convergeNG.user_service.dto.SignInRequest;
import com.convergeNG.user_service.dto.SignUpRequest;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.services.AuthService;

import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<GenericResponse<UserResponse>> signUp(@Validated @RequestBody SignUpRequest signUpRequest) {
        GenericResponse<UserResponse> response = authService.signUp(signUpRequest);

        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/signin")
    public ResponseEntity<GenericResponse<UserResponse>> signIn(@Validated @RequestBody SignInRequest signInRequest) {
        GenericResponse<UserResponse> response = authService.signIn(signInRequest);

        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/oauth2/google")
    public ResponseEntity<Map<String, Object>> getGoogleOAuthInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("authUrl", "/oauth2/authorization/google");
        response.put("message", "Redirect to this URL to initiate Google OAuth authentication");
        response.put("redirectUrl", "http://localhost:8080/login/oauth2/code/google");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/providers")
    public ResponseEntity<Map<String, Object>> getAvailableProviders() {
        Map<String, Object> response = new HashMap<>();
        response.put("providers", new String[] { "local", "google" });
        response.put("google", Map.of(
                "enabled", true,
                "authUrl", "/oauth2/authorization/google"));
        return ResponseEntity.ok(response);
    }
}