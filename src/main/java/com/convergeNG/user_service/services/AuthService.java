package com.convergeNG.user_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.convergeNG.user_service.dto.SignInRequest;
import com.convergeNG.user_service.dto.SignUpRequest;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.mapper.GenericMapper;
import com.convergeNG.user_service.repositories.UserRepository;
import com.convergeNG.user_service.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

import java.time.Instant;

@Service
@RequiredArgsConstructor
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
    private NotificationService notificationService;

    private final GenericMapper mapper;

    public GenericResponse<UserResponse> signUp(SignUpRequest signUpRequest) {

        try {
            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Username already exists")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            if (userRepository.existsByEmail(signUpRequest.getEmail())) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Email already exists")
                        .timestamp(Instant.now())
                        .status(400)
                        .build();
            }

            User user = mapper.toEntity(signUpRequest, User.class);
            String encodedPassword = passwordEncoder.encode(signUpRequest.getPassword());
            user.setPassword(encodedPassword);
            user.setProvider("LOCAL"); // Set provider for local users
            user.setEmailVerified(false); // Set default email verification status

            User savedUser = userRepository.save(user);

            // Send welcome email
            notificationService.sendWelcomeEmail(
                    savedUser.getEmail(),
                    savedUser.getFirst_name(),
                    savedUser.getLast_name(),
                    savedUser.getUsername());

            return GenericResponse.<UserResponse>builder()
                    .success(true)
                    .message("User registered successfully")
                    .data(mapper.toDto(savedUser, UserResponse.class))
                    .timestamp(Instant.now())
                    .status(201)
                    .build();
        } catch (Exception e) {
            logger.error("Failed to register user: {}", e.getMessage(), e);
            throw new RuntimeException("Internal server error", e);
        }
    }

    public GenericResponse<UserResponse> signIn(SignInRequest signInRequest) {
        try {
             logger.warn("Login to {}: {}", signInRequest.getUsernameOrEmail());
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            signInRequest.getUsernameOrEmail(),
                            signInRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            User user = userRepository.findByUsernameOrEmail(
                    signInRequest.getUsernameOrEmail(),
                    signInRequest.getUsernameOrEmail())
                    .orElseThrow(() -> new RuntimeException("Invalid credentials"));

            if (!passwordEncoder.matches(signInRequest.getPassword(), user.getPassword())) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("Invalid credentials")
                        .timestamp(Instant.now())
                        .status(401)
                        .build();
            }

            String token = tokenProvider.generateToken(authentication);
            UserResponse response = mapper.toDto(user, UserResponse.class);
            response.setToken(token); // attach token here

            return GenericResponse.<UserResponse>builder()
                    .success(true)
                    .message("User logged in successfully")
                    .data(response)
                    .timestamp(Instant.now())
                    .status(200)
                    .build();
        } catch (org.springframework.security.core.AuthenticationException e) {
            // Authentication exceptions are expected for bad credentials; return controlled response
            logger.warn("Failed to login (authentication failure): {}", e.getMessage());
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        } catch (Exception e) {
            logger.error("Failed to login: {}", e.getMessage(), e);
            throw new RuntimeException("Internal server error", e);
        }
    }
}