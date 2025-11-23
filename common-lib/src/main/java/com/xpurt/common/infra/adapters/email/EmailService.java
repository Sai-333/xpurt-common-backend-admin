package com.xpurt.common.infra.adapters.email;

import java.util.Map;

public interface EmailService {
    void sendEmail(String to, String subject, String templateName, Map<String, Object> variables);
    void sendSimpleEmail(String to, String subject, String body);
}

