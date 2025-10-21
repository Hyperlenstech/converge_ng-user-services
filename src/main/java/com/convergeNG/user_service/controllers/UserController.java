package com.convergeNG.user_service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.convergeNG.user_service.dto.GetUserDTO;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {
    @Autowired
    private final UserService userService;

    @GetMapping
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<UserResponse>>> getAllUsers() {
        GenericResponse<List<UserResponse>> response = userService.getAllUsers();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<UserResponse>> getUserById(@PathVariable Long id) {
        GenericResponse<UserResponse> response = userService.getUserById(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/update")
    public ResponseEntity<GenericResponse<UserResponse>> updateUser(@Validated @RequestBody GetUserDTO dto) {

        GenericResponse<UserResponse> response = userService.updateUser(dto);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<UserResponse>> deleteUser(@PathVariable Long id) {

        GenericResponse<UserResponse> response = userService.deleteUser(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<GenericResponse<UserResponse>> getUserByEmail(@PathVariable String email) {
        GenericResponse<UserResponse> response = userService.getUserByEmail(email);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/username")
    public ResponseEntity<GenericResponse<UserResponse>> getUserByUsername(@PathVariable String username) {
        GenericResponse<UserResponse> response = userService.getUserByUsername(username);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
