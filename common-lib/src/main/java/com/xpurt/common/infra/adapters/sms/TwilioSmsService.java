package com.xpurt.common.infra.adapters.sms;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class TwilioSmsService implements SmsService {
    private final String accountSid;
    private final String authToken;
    private final String fromNumber;

    public TwilioSmsService(String accountSid, String authToken, String fromNumber) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
    }

    @Override
    public void sendSms(String to, String message) {
        // TODO: Implement Twilio SMS sending
        // Add dependency: com.twilio.sdk:twilio:9.x
        // com.twilio.Twilio.init(accountSid, authToken);
        // Message.creator(new PhoneNumber(to), new PhoneNumber(fromNumber), message).create();
        log.info("Sending SMS via Twilio to {}: {}", to, message);
        throw new UnsupportedOperationException("Twilio SMS not yet implemented. Use mock for development.");
    }

    @Override
    public void sendSmsWithTemplate(String to, String templateId, Map<String, String> variables) {
        // TODO: Implement Twilio template-based SMS
        log.info("Sending templated SMS via Twilio to {} with template {}", to, templateId);
        throw new UnsupportedOperationException("Twilio SMS templates not yet implemented. Use mock for development.");
    }

    @Override
    public void sendOtp(String to, String otp) {
        String message = String.format("Your Xpurt Connect verification code is: %s. Valid for 10 minutes.", otp);
        sendSms(to, message);
    }
}

