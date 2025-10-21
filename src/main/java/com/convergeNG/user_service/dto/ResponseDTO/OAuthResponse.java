package com.convergeNG.user_service.dto.ResponseDTO;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthResponse {
    
    private String token;
    private String username;
    private String email;
    private String role;
    private String provider;
    private String profilePictureUrl;
    private Boolean emailVerified;
    private String message;
    private Boolean isNewUser;
}
