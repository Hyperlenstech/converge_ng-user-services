package com.convergeNG.user_service.dto.ResponseDTO;

import java.time.LocalDateTime;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String first_name;
    private String last_name;
    private String phone;
    private String bvn;
    private String nin;
    private String country;
    private String state;
    private String lga; 
    private String postalCode;
    private String address;
    private String role;
    private String status;
    private String provider;
    private String providerId;
    private String token;
    private String profileImage;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}