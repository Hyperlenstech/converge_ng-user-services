package com.convergeNG.user_service.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.convergeNG.user_service.dto.GetUserDTO;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.mapper.GenericMapper;
import com.convergeNG.user_service.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    @Autowired
    private UserRepository userRepository;

    private final GenericMapper mapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    // ✅ Use constructor injection — cleaner and testable
    // public UserService(UserRepository userRepository,
    // PasswordEncoder passwordEncoder) {
    // this.userRepository = userRepository;
    // this.passwordEncoder = passwordEncoder;
    // }

    public UserDetails loadUserByUsername(String username) throws
    UsernameNotFoundException {
    User user = userRepository.findByUsernameOrEmail(username, username)
    .orElseThrow(() -> new UsernameNotFoundException("User not found: " +
    username));

    String password = user.getPassword();
    if (password == null) {
    password = "{noop}OAUTH_USER";
    }

    return org.springframework.security.core.userdetails.User.builder()
    .username(user.getUsername())
    .password(password)
    .authorities(user.getRole().name())
    .build();
    }

    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }

        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return userRepository.save(user);
    }

    public GenericResponse<List<UserResponse>> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();

            // Map each user to UserResponseDTO
            List<UserResponse> userDTOs = mapper.toDtoList(users, UserResponse.class);

            return GenericResponse.<List<UserResponse>>builder()
                    .success(true)
                    .message(userDTOs.isEmpty() ? "No users found" : "Users retrieved successfully")
                    .data(userDTOs)
                    .status(200)
                    .timestamp(Instant.now())
                    .build();
        } catch (Exception e) {
            return GenericResponse.<List<UserResponse>>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<UserResponse> getUserById(Long id) {
        try {
            Optional<User> user = userRepository.findById(id);
            if (user.isEmpty()) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("User not found")
                        .timestamp(Instant.now())
                        .status(404)
                        .build();
            }

            UserResponse responseDTO = mapper.toDto(user.get(), UserResponse.class);

            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(responseDTO)
                    .message("Users found(s)")
                    .timestamp(Instant.now())
                    .status(200)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<UserResponse> getUserByUsername(String username) {
        try {
            Optional<User> user = userRepository.findByUsername(username);
            if (user.isEmpty()) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("User not found")
                        .timestamp(Instant.now())
                        .status(404)
                        .build();
            }

            UserResponse responseDTO = mapper.toDto(user.get(), UserResponse.class);

            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(responseDTO)
                    .message("Users found(s)")
                    .timestamp(Instant.now())
                    .status(200)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<UserResponse> getUserByEmail(String email) {

        try {
            Optional<User> user = userRepository.findByEmail(email);
            if (user.isEmpty()) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("User not found")
                        .timestamp(Instant.now())
                        .status(404)
                        .build();
            }

            UserResponse responseDTO = mapper.toDto(user.get(), UserResponse.class);

            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(responseDTO)
                    .message("Users found(s)")
                    .timestamp(Instant.now())
                    .status(200)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<UserResponse> updateUser(GetUserDTO dto) {
        try {
            Optional<User> user = userRepository.findByEmail(dto.getEmail());

            if (user.isEmpty()) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("User not found")
                        .timestamp(Instant.now())
                        .status(404)
                        .build();
            }

            User updatedUser = mapper.toEntity(dto, User.class);
            updatedUser.setUpdatedAt(LocalDateTime.now());

            return GenericResponse.<UserResponse>builder()
                    .success(true)
                    .message("User updated successfully")
                    .data(mapper.toDto(updatedUser, UserResponse.class))
                    .timestamp(Instant.now())
                    .status(200)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    public GenericResponse<UserResponse> deleteUser(Long id) {

        try {
            Optional<User> user = userRepository.findById(id);

            if (user.isEmpty()) {
                return GenericResponse.<UserResponse>builder()
                        .success(false)
                        .data(null)
                        .message("User not found")
                        .timestamp(Instant.now())
                        .status(404)
                        .build();
            }

            userRepository.deleteById(id);

            return GenericResponse.<UserResponse>builder()
                    .success(true)
                    .message("User updated successfully")
                    .data(null)
                    .timestamp(Instant.now())
                    .status(200)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

}
