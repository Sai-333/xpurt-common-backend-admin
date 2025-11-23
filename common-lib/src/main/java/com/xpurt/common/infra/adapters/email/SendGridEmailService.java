package com.xpurt.common.infra.adapters.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class SendGridEmailService implements EmailService {
    @Value("${email.sendgrid.api-key:}")
    private String apiKey;

    @Value("${email.sendgrid.from:}")
    private String fromEmail;

    @Override
    public void sendEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        // TODO: Implement SendGrid integration
        log.info("Sending email via SendGrid to {} with template {}", to, templateName);
        // Mock implementation for now
    }

    @Override
    public void sendSimpleEmail(String to, String subject, String body) {
        // TODO: Implement SendGrid simple email
        log.info("Sending simple email via SendGrid to {}: {}", to, subject);
        // Mock implementation for now
    }
}

