package com.convergeNG.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.convergeNG.user_service.dto.GetUserDTO;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.entity.enums.UserRole;
import com.convergeNG.user_service.mapper.GenericMapper;
import com.convergeNG.user_service.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private GenericMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(mapper);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
        ReflectionTestUtils.setField(userService, "passwordEncoder", passwordEncoder);
    }

    @Test
    void createUserSuccess() {
        User user = new User();
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setPassword("secret123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("jdoe");
        savedUser.setEmail("jdoe@example.com");
        savedUser.setPassword("encodedPassword");

        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(savedUser);

        User result = userService.createUser(user);

        assertEquals(savedUser, result);
        assertEquals("encodedPassword", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void duplicateUsernameThrowsRuntimeException() {
        User user = new User();
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setPassword("secret123");

        when(userRepository.existsByUsername("jdoe")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.createUser(user));

        assertEquals("Username is already taken!", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void duplicateEmailThrowsRuntimeException() {
        User user = new User();
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");
        user.setPassword("secret123");

        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.createUser(user));

        assertEquals("Email is already in use!", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void oauthUsersLoadWithRandomFallbackPassword() {
        User oauthUser = new User();
        oauthUser.setUsername("oauth@example.com");
        oauthUser.setEmail("oauth@example.com");
        oauthUser.setPassword(null);
        oauthUser.setRole(UserRole.USER);

        when(userRepository.findByUsernameOrEmail("oauth@example.com", "oauth@example.com"))
                .thenReturn(Optional.of(oauthUser));

        UserDetails userDetails = userService.loadUserByUsername("oauth@example.com");

        assertEquals("oauth@example.com", userDetails.getUsername());
        assertNotNull(userDetails.getPassword());
        assertFalse(userDetails.getPassword().isBlank());
        assertFalse(userDetails.getPassword().contains("OAUTH_USER"));
    }

    @Test
    void oauthUsersReceiveUniqueFallbackPasswords() {
        User firstUser = new User();
        firstUser.setUsername("first@example.com");
        firstUser.setEmail("first@example.com");
        firstUser.setPassword(null);
        firstUser.setRole(UserRole.USER);

        User secondUser = new User();
        secondUser.setUsername("second@example.com");
        secondUser.setEmail("second@example.com");
        secondUser.setPassword(null);
        secondUser.setRole(UserRole.USER);

        when(userRepository.findByUsernameOrEmail("first@example.com", "first@example.com"))
                .thenReturn(Optional.of(firstUser));
        when(userRepository.findByUsernameOrEmail("second@example.com", "second@example.com"))
                .thenReturn(Optional.of(secondUser));

        UserDetails firstDetails = userService.loadUserByUsername("first@example.com");
        UserDetails secondDetails = userService.loadUserByUsername("second@example.com");

        assertNotEquals(firstDetails.getPassword(), secondDetails.getPassword());
        assertFalse(firstDetails.getPassword().contains("OAUTH_USER"));
        assertFalse(secondDetails.getPassword().contains("OAUTH_USER"));
    }

    @Test
    void userResponsesDoNotExposePasswordField() {
        assertFalse(Arrays.stream(UserResponse.class.getDeclaredFields())
                .anyMatch(field -> field.getName().equals("password")));
    }

    @Test
    void sourceDoesNotContainHardcodedOAuthCredential() throws IOException {
        String source = Files.readString(Path.of("src/main/java/com/convergeNG/user_service/services/UserService.java"));

        assertFalse(source.contains("{noop}OAUTH_USER"));
        assertFalse(source.contains("OAUTH_USER"));
    }

    @Test
    void getUserByIdReturnsUserWhenPresent() {
        User user = new User();
        user.setId(42L);
        user.setUsername("jdoe");
        user.setEmail("jdoe@example.com");

        UserResponse response = new UserResponse();
        response.setId(42L);
        response.setUsername("jdoe");
        response.setEmail("jdoe@example.com");

        when(userRepository.findById(42L)).thenReturn(Optional.of(user));
        when(mapper.toDto(user, UserResponse.class)).thenReturn(response);

        GenericResponse<UserResponse> result = userService.getUserById(42L);

        assertEquals(200, result.getStatus());
        assertNotNull(result.getData());
        assertEquals("jdoe@example.com", result.getData().getEmail());
    }

    @Test
    void getUserByIdReturnsNotFoundWhenMissing() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        GenericResponse<UserResponse> result = userService.getUserById(999L);

        assertFalse(result.isSuccess());
        assertEquals(404, result.getStatus());
        assertEquals("User not found", result.getMessage());
    }

    @Test
    void updateUserReturnsUpdatedUser() {
        GetUserDTO dto = new GetUserDTO();
        dto.setEmail("jdoe@example.com");
        dto.setUsername("jdoe");
        dto.setFirst_name("John");
        dto.setLast_name("Doe");
        dto.setPhone_number("08012345678");

        User existingUser = new User();
        existingUser.setEmail("jdoe@example.com");

        User updatedUser = new User();
        updatedUser.setEmail("jdoe@example.com");
        updatedUser.setUsername("jdoe");
        updatedUser.setFirst_name("John");
        updatedUser.setLast_name("Doe");
        updatedUser.setUpdatedAt(LocalDateTime.now());

        UserResponse response = new UserResponse();
        response.setEmail("jdoe@example.com");
        response.setUsername("jdoe");

        when(userRepository.findByEmail("jdoe@example.com")).thenReturn(Optional.of(existingUser));
        when(mapper.toEntity(dto, User.class)).thenReturn(updatedUser);
        when(mapper.toDto(updatedUser, UserResponse.class)).thenReturn(response);

        GenericResponse<UserResponse> result = userService.updateUser(dto);

        assertTrue(result.isSuccess());
        assertEquals(200, result.getStatus());
        assertEquals("User updated successfully", result.getMessage());
        assertEquals("jdoe", result.getData().getUsername());
    }
}
