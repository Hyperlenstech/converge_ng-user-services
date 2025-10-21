package com.convergeNG.user_service.dto.ResponseDTO;

import java.time.LocalDateTime;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyCodeResponse {
    private String email;
    private boolean verified;
    private LocalDateTime verifiedAt;

}
