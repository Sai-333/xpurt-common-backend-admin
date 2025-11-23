package com.xpurt.notification.infra.messaging;

import com.xpurt.common.event.ApplicationSubmittedEvent;
import com.xpurt.common.event.DomainEvent;
import com.xpurt.common.infra.adapters.email.EmailService;
import com.xpurt.common.infra.adapters.push.PushNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventConsumer {
    private final EmailService emailService;
    private final PushNotificationService pushNotificationService;

    @KafkaListener(topics = "application-submitted", groupId = "notification-service")
    public void handleApplicationSubmitted(DomainEvent event) {
        if (event instanceof ApplicationSubmittedEvent appEvent) {
            log.info("Received ApplicationSubmittedEvent for application {}", appEvent.getApplicationId());
            
            // Send email notification
            emailService.sendSimpleEmail(
                    "employer@example.com", // TODO: Get actual employer email
                    "New Application Received",
                    "A new application has been submitted for job " + appEvent.getJobId()
            );
            
            // Send push notification
            Map<String, Object> data = new HashMap<>();
            data.put("applicationId", appEvent.getApplicationId().toString());
            data.put("jobId", appEvent.getJobId().toString());
            pushNotificationService.sendNotificationToUser(
                    appEvent.getOrgId().toString(),
                    "New Application",
                    "A candidate has applied to your job posting",
                    data
            );
        }
    }
}

