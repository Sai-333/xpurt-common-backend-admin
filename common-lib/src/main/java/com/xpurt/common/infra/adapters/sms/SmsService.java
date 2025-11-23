package com.xpurt.common.infra.adapters.sms;

import java.util.Map;

public interface SmsService {
    void sendSms(String to, String message);
    void sendSmsWithTemplate(String to, String templateId, Map<String, String> variables);
    void sendOtp(String to, String otp);
}
