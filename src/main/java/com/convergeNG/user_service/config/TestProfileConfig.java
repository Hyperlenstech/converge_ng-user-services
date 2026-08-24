package com.convergeNG.user_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.convergeNG.user_service.services.NotificationService;

@Configuration
@Profile("test")
public class TestProfileConfig {

    @Bean
    public NotificationService notificationService() {
        return new NotificationService();
    }
}
