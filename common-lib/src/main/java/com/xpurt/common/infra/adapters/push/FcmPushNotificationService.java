package com.xpurt.common.infra.adapters.push;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class FcmPushNotificationService implements PushNotificationService {
    @Value("${push.fcm.server-key:}")
    private String serverKey;

    @Override
    public void sendNotification(String deviceToken, String title, String body, Map<String, Object> data) {
        // TODO: Implement FCM push notification
        log.info("Sending push notification via FCM to device {}: {}", deviceToken, title);
        // Mock implementation for now
    }

    @Override
    public void sendNotificationToUser(String userId, String title, String body, Map<String, Object> data) {
        // TODO: Implement FCM push notification to user
        log.info("Sending push notification via FCM to user {}: {}", userId, title);
        // Mock implementation for now
    }
}

