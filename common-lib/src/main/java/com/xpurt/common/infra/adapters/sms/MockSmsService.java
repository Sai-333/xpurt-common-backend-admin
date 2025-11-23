package com.xpurt.common.infra.adapters.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class MockSmsService implements SmsService {
    private static final Logger log = LoggerFactory.getLogger(MockSmsService.class);
    private final String logFilePath;

    public MockSmsService(String logFilePath) {
        this.logFilePath = logFilePath != null ? logFilePath : "./logs/sms-mock.log";
        try {
            Path logPath = Paths.get(this.logFilePath);
            Files.createDirectories(logPath.getParent());
        } catch (IOException e) {
            log.warn("Failed to create SMS log directory", e);
        }
    }

    @Override
    public void sendSms(String to, String message) {
        String logEntry = String.format("[%s] SMS to %s: %s%n", 
                DateTimeFormatter.ISO_INSTANT.format(Instant.now()), to, message);
        
        log.info("📱 MOCK SMS to {}: {}", to, message);
        
        try {
            Path logPath = Paths.get(logFilePath);
            Files.writeString(logPath, logEntry, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("Failed to write SMS log", e);
        }
    }

    @Override
    public void sendSmsWithTemplate(String to, String templateId, Map<String, String> variables) {
        String message = String.format("Template: %s, Variables: %s", templateId, variables);
        sendSms(to, message);
    }

    @Override
    public void sendOtp(String to, String otp) {
        String message = String.format("Your Xpurt Connect verification code is: %s. Valid for 10 minutes.", otp);
        sendSms(to, message);
    }
}

