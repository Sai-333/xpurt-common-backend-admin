package com.xpurt.common.infra.adapters.push;

import java.util.Map;

public interface PushNotificationService {
    void sendNotification(String deviceToken, String title, String body, Map<String, Object> data);
    void sendNotificationToUser(String userId, String title, String body, Map<String, Object> data);
}

