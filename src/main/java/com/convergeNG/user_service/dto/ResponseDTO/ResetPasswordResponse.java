package com.convergeNG.user_service.dto.ResponseDTO;

import java.time.LocalDateTime;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordResponse {
    private String email;
    private LocalDateTime resetAt;
}

