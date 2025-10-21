package com.convergeNG.user_service.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;

import com.convergeNG.user_service.dto.EmailMessage;

import java.util.HashMap;
import java.util.Map;

@Service
@Profile({"dev", "default"})
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired(required = false)
    private FreeMarkerConfigurer freemarkerConfigurer;

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Value("${spring.mail.username:no-reply@convergeng.dev}")
    private String fromEmail;

    @Value("${spring.application.name:ConvergeNG}")
    private String appName;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.simulation-mode:true}")
    private boolean simulationMode;

    /**
     * Sends or simulates a welcome email.
     */
    public void sendWelcomeEmail(String to, String firstName, String lastName, String username) {
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("firstName", firstName);
            variables.put("lastName", lastName);
            variables.put("username", username);
            variables.put("email", to);
            variables.put("accountType", "Standard User");
            variables.put("registrationDate", java.time.LocalDateTime.now().toString());
            variables.put("loginUrl", baseUrl + "/login");

            EmailMessage emailMessage = new EmailMessage(
                    to,
                    "Welcome to " + appName + "! 🎉",
                    "welcome-email.html",
                    variables,
                    null, 0, "WELCOME"
            );

            sendOrSimulate(emailMessage);
        } catch (Exception e) {
            logger.error("❌ Error preparing welcome email for {}: {}", to, e.getMessage(), e);
        }
    }

    /**
     * Sends or simulates a password reset email.
     */
    public void sendForgetPasswordEmail(String to, String firstName, String lastName, String verificationCode) {
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("firstName", firstName);
            variables.put("lastName", lastName);
            variables.put("email", to);
            variables.put("verificationCode", verificationCode);

            EmailMessage emailMessage = new EmailMessage(
                    to,
                    "Password Reset Code - " + appName,
                    "forget-password-email.html",
                    variables,
                    null, 0, "FORGET_PASSWORD"
            );

            sendOrSimulate(emailMessage);
        } catch (Exception e) {
            logger.error("❌ Error preparing password reset email for {}: {}", to, e.getMessage(), e);
        }
    }

    /**
     * Graceful fallback for RabbitMQ or MailSender not connected.
     */
    private void sendOrSimulate(EmailMessage emailMessage) {
        if (simulationMode) {
            logSimulation(emailMessage);
            return;
        }

        try {
            if (rabbitTemplate != null) {
                rabbitTemplate.convertAndSend("email.queue", emailMessage);
                logger.info("✅ Queued email for: {}", emailMessage.getTo());
            } else {
                logger.warn("⚠️ RabbitMQ not available, sending directly...");
                sendEmailDirectly(emailMessage);
            }
        } catch (Exception e) {
            logger.warn("⚠️ RabbitMQ unavailable, simulating email send instead: {}", e.getMessage());
            logSimulation(emailMessage);
        }
    }

    /**
     * Simulates email sending during development.
     */
    private void logSimulation(EmailMessage emailMessage) {
        logger.info("🧩 [SIMULATION MODE] Email queued for {}", emailMessage.getTo());
        logger.info("📧 Subject: {}", emailMessage.getSubject());
        logger.info("📝 Template: {}", emailMessage.getTemplateName());
        logger.debug("Variables: {}", emailMessage.getTemplateVariables());
    }

    /**
     * Sends email directly (only if SMTP available).
     */
    public void sendEmailDirectly(EmailMessage emailMessage) {
        if (simulationMode || mailSender == null) {
            logger.warn("⚠️ Email sending disabled or MailSender not available. Skipping send for {}", emailMessage.getTo());
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(emailMessage.getTo());
            helper.setSubject(emailMessage.getSubject());
            helper.setText(processTemplate(emailMessage.getTemplateName(), emailMessage.getTemplateVariables()), true);

            mailSender.send(mimeMessage);
            logger.info("✅ Email sent successfully to: {}", emailMessage.getTo());
        } catch (MessagingException e) {
            logger.error("❌ Error sending email to {}: {}", emailMessage.getTo(), e.getMessage(), e);
        }
    }

    private String processTemplate(String templateName, Map<String, Object> variables) {
        if (freemarkerConfigurer == null) {
            return "⚠️ [DEV MODE] Missing FreeMarker config: " + templateName;
        }

        try {
            return FreeMarkerTemplateUtils.processTemplateIntoString(
                    freemarkerConfigurer.getConfiguration().getTemplate(templateName),
                    variables
            );
        } catch (Exception e) {
            logger.error("❌ Error processing template {}: {}", templateName, e.getMessage(), e);
            return "Error generating template.";
        }
    }
}

