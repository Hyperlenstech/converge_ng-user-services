package com.convergeNG.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.dto.SignInRequest;
import com.convergeNG.user_service.dto.SignUpRequest;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.mapper.GenericMapper;
import com.convergeNG.user_service.repositories.UserRepository;
import com.convergeNG.user_service.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private NotificationService notificationService;

    @Mock
    private GenericMapper mapper;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(mapper);
        ReflectionTestUtils.setField(authService, "userRepository", userRepository);
        ReflectionTestUtils.setField(authService, "passwordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(authService, "authenticationManager", authenticationManager);
        ReflectionTestUtils.setField(authService, "tokenProvider", tokenProvider);
        ReflectionTestUtils.setField(authService, "notificationService", notificationService);
    }

    @Test
    void signUpSuccess() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("jdoe");
        request.setEmail("jdoe@example.com");
        request.setPassword("secret123");
        request.setFirst_name("John");
        request.setLast_name("Doe");
        request.setPhone_number("08012345678");

        User user = new User();
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setPassword("encoded");
        user.setFirst_name("John");
        user.setLast_name("Doe");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("jdoe");
        savedUser.setEmail("jdoe@example.com");
        savedUser.setFirst_name("John");
        savedUser.setLast_name("Doe");
        savedUser.setProvider("LOCAL");

        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setUsername("jdoe");
        response.setEmail("jdoe@example.com");

        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(false);
        when(mapper.toEntity(request, User.class)).thenReturn(user);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(userRepository.save(user)).thenReturn(savedUser);
        when(mapper.toDto(savedUser, UserResponse.class)).thenReturn(response);

        GenericResponse<UserResponse> result = authService.signUp(request);

        assertTrue(result.isSuccess());
        assertEquals(201, result.getStatus());
        assertEquals("User registered successfully", result.getMessage());
        assertSame(response, result.getData());
        verify(notificationService).sendWelcomeEmail("jdoe@example.com", "John", "Doe", "jdoe");
    }

    @Test
    void duplicateEmailReturnsBadRequest() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("jdoe");
        request.setEmail("jdoe@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(true);

        GenericResponse<UserResponse> result = authService.signUp(request);

        assertFalse(result.isSuccess());
        assertEquals(400, result.getStatus());
        assertEquals("Email already exists", result.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void duplicateUsernameReturnsBadRequest() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("jdoe");
        request.setEmail("jdoe@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByUsername("jdoe")).thenReturn(true);

        GenericResponse<UserResponse> result = authService.signUp(request);

        assertFalse(result.isSuccess());
        assertEquals(400, result.getStatus());
        assertEquals("Username already exists", result.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void signInSuccess() {
        SignInRequest request = new SignInRequest("jdoe@example.com", "secret123");
        Authentication authentication = new UsernamePasswordAuthenticationToken("jdoe@example.com", "secret123");

        User user = new User();
        user.setId(10L);
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setPassword("encodedPassword");

        UserResponse response = new UserResponse();
        response.setId(10L);
        response.setUsername("jdoe");
        response.setEmail("jdoe@example.com");

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(userRepository.findByUsernameOrEmail("jdoe@example.com", "jdoe@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "encodedPassword")).thenReturn(true);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(mapper.toDto(user, UserResponse.class)).thenReturn(response);

        GenericResponse<UserResponse> result = authService.signIn(request);

        assertTrue(result.isSuccess());
        assertEquals(200, result.getStatus());
        assertEquals("User logged in successfully", result.getMessage());
        assertEquals("jwt-token", result.getData().getToken());
    }

    @Test
    void invalidCredentialsReturnsUnauthorized() {
        SignInRequest request = new SignInRequest("jdoe@example.com", "wrong-secret");
        Authentication authentication = new UsernamePasswordAuthenticationToken("jdoe@example.com", "wrong-secret");

        User user = new User();
        user.setId(10L);
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setPassword("encodedPassword");

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(userRepository.findByUsernameOrEmail("jdoe@example.com", "jdoe@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-secret", "encodedPassword")).thenReturn(false);

        GenericResponse<UserResponse> result = authService.signIn(request);

        assertFalse(result.isSuccess());
        assertEquals(401, result.getStatus());
        assertEquals("Invalid credentials", result.getMessage());
    }

    @Test
    void authenticationFailureReturnsInternalServerError() {
        SignInRequest request = new SignInRequest("jdoe@example.com", "secret123");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        GenericResponse<UserResponse> result = authService.signIn(request);

        assertFalse(result.isSuccess());
        assertEquals(500, result.getStatus());
        assertEquals("Internal server error", result.getMessage());
    }
}
