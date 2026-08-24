package com.convergeNG.user_service.dto;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage {
    
    private String to;
    private String subject;
    private String templateName;
    private Map<String, Object> templateVariables;
    private LocalDateTime scheduledAt;
    private int priority;
    private String messageType; // WELCOME, FORGET_PASSWORD, EMAIL_VERIFICATION, etc.
}

