package com.convergeNG.user_service.services;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.listener.MessageListenerContainer;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import com.convergeNG.user_service.configs.RabbitMQConfig;
import com.convergeNG.user_service.dto.EmailMessage;

@Service
@Profile({"dev", "default"})
public class EmailMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(EmailMessageListener.class);

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private RabbitListenerEndpointRegistry listenerRegistry;

    @Value("${app.simulation-mode:true}")
    private boolean simulationMode;

    @Value("${spring.rabbitmq.host:localhost}")
    private String rabbitHost;

    @Value("${spring.rabbitmq.port:5672}")
    private int rabbitPort;

    /**
     * Only start listeners if RabbitMQ is reachable and simulation mode is off.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void conditionalListenerStartup() {
        if (simulationMode) {
            disableAllListeners("Simulation mode enabled");
            return;
        }

        // Check if RabbitMQ connection works
        try (java.net.Socket socket = new java.net.Socket()) {
            socket.connect(new java.net.InetSocketAddress(rabbitHost, rabbitPort), 2000);
            logger.info("✅ RabbitMQ detected at {}:{}", rabbitHost, rabbitPort);
        } catch (Exception e) {
            disableAllListeners("RabbitMQ not reachable at startup (" + e.getMessage() + ")");
        }
    }

    /**
     * Gracefully disables all RabbitListeners if RabbitMQ isn’t available.
     */
    private void disableAllListeners(String reason) {
        if (listenerRegistry != null) {
            listenerRegistry.getListenerContainers().forEach(MessageListenerContainer::stop);
        }
        logger.warn("⚠️ RabbitMQ listeners disabled — {}", reason);
    }

    /**
     * Handles normal email messages (only runs when listeners are active).
     */
    @org.springframework.amqp.rabbit.annotation.RabbitListener(
            id = "emailMessageListener",
            queues = RabbitMQConfig.EMAIL_QUEUE,
            autoStartup = "true"
    )
    public void handleEmailMessage(EmailMessage emailMessage) {
        try {
            logger.info("📩 Received email message for: {}", emailMessage.getTo());
            if (notificationService != null) {
                notificationService.sendEmailDirectly(emailMessage);
                logger.info("✅ Email processed successfully for: {}", emailMessage.getTo());
            } else {
                logger.warn("⚠️ NotificationService unavailable — skipping email for {}", emailMessage.getTo());
            }
        } catch (Exception e) {
            logger.error("❌ Error processing email for {}: {}", emailMessage.getTo(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Handles dead-letter queue messages (DLQ).
     */
    @org.springframework.amqp.rabbit.annotation.RabbitListener(
            id = "emailDeadLetterListener",
            queues = RabbitMQConfig.EMAIL_DLQ,
            autoStartup = "true"
    )
    public void handleDeadLetterMessage(EmailMessage emailMessage) {
        logger.error("💀 DLQ message received for {} — email failed permanently.", emailMessage.getTo());
        // In the future, add retry alert or database log here
    }
}

