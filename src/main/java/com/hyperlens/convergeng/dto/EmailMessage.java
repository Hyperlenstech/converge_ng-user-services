package com.hyperlens.convergeng.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class EmailMessage {
    
    private String to;
    private String subject;
    private String templateName;
    private Map<String, Object> templateVariables;
    private LocalDateTime scheduledAt;
    private int priority;
    private String messageType; // WELCOME, FORGET_PASSWORD, EMAIL_VERIFICATION, etc.
    
    // Constructors
    public EmailMessage() {}
    
    public EmailMessage(String to, String subject, String templateName, Map<String, Object> templateVariables) {
        this.to = to;
        this.subject = subject;
        this.templateName = templateName;
        this.templateVariables = templateVariables;
        this.scheduledAt = LocalDateTime.now();
        this.priority = 1;
    }
    
    public EmailMessage(String to, String subject, String templateName, Map<String, Object> templateVariables, String messageType) {
        this.to = to;
        this.subject = subject;
        this.templateName = templateName;
        this.templateVariables = templateVariables;
        this.scheduledAt = LocalDateTime.now();
        this.priority = 1;
        this.messageType = messageType;
    }
    
    // Getters and Setters
    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    
    public Map<String, Object> getTemplateVariables() { return templateVariables; }
    public void setTemplateVariables(Map<String, Object> templateVariables) { this.templateVariables = templateVariables; }
    
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    
    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }
}

