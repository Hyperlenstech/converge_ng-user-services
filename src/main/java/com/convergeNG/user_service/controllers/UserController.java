package com.convergeNG.user_service.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.convergeNG.user_service.DTO.RegisterUserDTO;
import com.convergeNG.user_service.models.User;
import com.convergeNG.user_service.services.UserService;

@RestController
@RequestMapping("/users")
@CrossOrigin
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Validated @RequestBody RegisterUserDTO dto) {

        User newUser = userService.registerUser(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }
}
