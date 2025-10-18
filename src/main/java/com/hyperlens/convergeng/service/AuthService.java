package com.hyperlens.convergeng.service;

import com.hyperlens.convergeng.dto.AuthResponse;
import com.hyperlens.convergeng.dto.SignInRequest;
import com.hyperlens.convergeng.dto.SignUpRequest;
import com.hyperlens.convergeng.entity.User;
import com.hyperlens.convergeng.repository.UserRepository;
import com.hyperlens.convergeng.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserValidationService userValidationService;

    @Autowired
    private NotificationService notificationService;

    public AuthResponse signUp(SignUpRequest signUpRequest) {
        logger.info("Starting user registration for: {}", signUpRequest.getUsername());
        
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }

        // Validate BVN, NIN, and Address before creating user
        logger.info("Validating user credentials for: {}", signUpRequest.getUsername());
        Map<String, Object> validationResults = userValidationService.validateUserCredentials(signUpRequest);
        
        if (!(Boolean) validationResults.get("isValid")) {
            List<String> errors = (List<String>) validationResults.get("errors");
            String errorMessage = String.join(", ", errors);
            logger.error("User validation failed for {}: {}", signUpRequest.getUsername(), errorMessage);
            throw new RuntimeException("User validation failed: " + errorMessage);
        }

        // Create user with hashed password
        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setFirstName(signUpRequest.getFirstName());
        user.setLastName(signUpRequest.getLastName());
        user.setPhone(signUpRequest.getPhone());
        user.setBvn(signUpRequest.getBvn());
        user.setNin(signUpRequest.getNin());
        user.setCountry(signUpRequest.getCountry());
        user.setState(signUpRequest.getState());
        user.setLga(signUpRequest.getLga());
        user.setPostalCode(signUpRequest.getPostalCode());
        user.setAddress(signUpRequest.getAddress());
        user.setProvider("LOCAL"); // Set provider for local users
        user.setEmailVerified(false); // Set default email verification status

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", savedUser.getUsername());

        // Send welcome email
        try {
            notificationService.sendWelcomeEmail(
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getUsername()
            );
        } catch (Exception e) {
            logger.warn("Failed to send welcome email to {}: {}", savedUser.getEmail(), e.getMessage());
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        signUpRequest.getUsername(),
                        signUpRequest.getPassword()
                )
        );

        String token = tokenProvider.generateToken(authentication);

        return new AuthResponse(token, savedUser.getUsername(), savedUser.getEmail(), savedUser.getRole().name());
    }

    public AuthResponse signIn(SignInRequest signInRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        signInRequest.getUsernameOrEmail(),
                        signInRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsernameOrEmail(
                signInRequest.getUsernameOrEmail(),
                signInRequest.getUsernameOrEmail()
        ).orElseThrow(() -> new RuntimeException("User not found"));

        String token = tokenProvider.generateToken(authentication);

        return new AuthResponse(token, user.getUsername(), user.getEmail(), user.getRole().name());
    }
}