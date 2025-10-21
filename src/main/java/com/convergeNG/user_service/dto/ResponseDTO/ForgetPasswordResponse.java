package com.convergeNG.user_service.dto.ResponseDTO;

import java.time.LocalDateTime;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgetPasswordResponse {
    private String email;
    private LocalDateTime sentAt;
    private int expiryMinutes;
}

