package com.convergeNG.user_service;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import com.convergeNG.user_service.services.NotificationService;

@TestConfiguration
public class TestBeansConfiguration {

    @Bean
    public NotificationService notificationService() {
        // Provide a simple NotificationService instance for tests (uses optional autowired fields)
        return new NotificationService();
    }
}
