package com.hyperlens.convergeng.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/oauth2")
@CrossOrigin(origins = "*")
public class OAuthController {

    @GetMapping("/authorization/google")
    public ResponseEntity<Map<String, Object>> getGoogleAuthUrl() {
        Map<String, Object> response = new HashMap<>();
        response.put("authUrl", "/oauth2/authorization/google");
        response.put("message", "Redirect to this URL to initiate Google OAuth authentication");
        response.put("redirectUrl", "http://localhost:8080/login/oauth2/code/google");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/login/google")
    public ResponseEntity<Map<String, Object>> initiateGoogleLogin() {
        Map<String, Object> response = new HashMap<>();
        response.put("authUrl", "/oauth2/authorization/google");
        response.put("message", "Use this URL to redirect users for Google authentication");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getOAuthStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("google", "enabled");
        response.put("message", "Google OAuth is configured and ready");
        return ResponseEntity.ok(response);
    }
}
