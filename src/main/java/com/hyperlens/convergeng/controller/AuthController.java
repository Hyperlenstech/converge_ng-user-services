package com.hyperlens.convergeng.controller;

import com.hyperlens.convergeng.dto.AuthResponse;
import com.hyperlens.convergeng.dto.SignInRequest;
import com.hyperlens.convergeng.dto.SignUpRequest;
import com.hyperlens.convergeng.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signUp(@Valid @RequestBody SignUpRequest signUpRequest) {
        try {
            AuthResponse response = authService.signUp(signUpRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signIn(@Valid @RequestBody SignInRequest signInRequest) {
        try {
            AuthResponse response = authService.signIn(signInRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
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
        response.put("providers", new String[]{"local", "google"});
        response.put("google", Map.of(
            "enabled", true,
            "authUrl", "/oauth2/authorization/google"
        ));
        return ResponseEntity.ok(response);
    }
}