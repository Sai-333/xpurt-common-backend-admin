package com.xpurt.common.infra.adapters.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class SmsConfig {
    private static final Logger log = LoggerFactory.getLogger(SmsConfig.class);

    @Bean
    @Primary
    @ConditionalOnProperty(name = "sms.type", havingValue = "mock", matchIfMissing = true)
    public SmsService mockSmsService() {
        log.info("Configuring MockSmsService as the SMS implementation (logs to file)");
        return new MockSmsService(null); // Uses default log path
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "sms.type", havingValue = "twilio")
    public SmsService twilioSmsService(
            @Value("${sms.twilio.account-sid:}") String accountSid,
            @Value("${sms.twilio.auth-token:}") String authToken,
            @Value("${sms.twilio.from-number:}") String fromNumber) {
        log.info("Configuring TwilioSmsService as the SMS implementation");
        return new TwilioSmsService(accountSid, authToken, fromNumber);
    }
}

