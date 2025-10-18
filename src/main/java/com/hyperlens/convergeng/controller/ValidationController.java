package com.hyperlens.convergeng.controller;

import com.hyperlens.convergeng.dto.*;
import com.hyperlens.convergeng.service.UserValidationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/validation")
@CrossOrigin(origins = "*")
public class ValidationController {
    
    @Autowired
    private UserValidationService userValidationService;
    
    @PostMapping("/bvn")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<BvnValidationResponse> validateBvn(@Valid @RequestBody BvnValidationRequest request) {
        try {
            BvnValidationResponse response = userValidationService.validateBvnOnly(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            BvnValidationResponse errorResponse = new BvnValidationResponse(false, 
                "BVN validation failed: " + e.getMessage(), "ERROR");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/nin")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<NinValidationResponse> validateNin(@Valid @RequestBody NinValidationRequest request) {
        try {
            NinValidationResponse response = userValidationService.validateNinOnly(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            NinValidationResponse errorResponse = new NinValidationResponse(false, 
                "NIN validation failed: " + e.getMessage(), "ERROR");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/address")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ValidationResponse> validateAddress(@Valid @RequestBody AddressValidationRequest request) {
        try {
            ValidationResponse response = userValidationService.validateAddressOnly(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ValidationResponse errorResponse = new ValidationResponse(false, 
                "Address validation failed: " + e.getMessage(), "ERROR");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/user")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> validateUser(@Valid @RequestBody SignUpRequest request) {
        try {
            Map<String, Object> response = userValidationService.validateUserCredentials(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = Map.of(
                "isValid", false,
                "errors", java.util.List.of("User validation failed: " + e.getMessage())
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
