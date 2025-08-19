package com.example.Khangla.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class WebSocketNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void sendNotificationToUser(String userEmail, String message) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("message", message);
        notification.put("timestamp", LocalDateTime.now());
        notification.put("type", "info");
        
        // Send to specific user channel
        messagingTemplate.convertAndSend("/topic/notifications/" + userEmail, notification);
    }

    public void sendGlobalNotification(String message) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("message", message);
        notification.put("timestamp", LocalDateTime.now());
        notification.put("type", "global");
        
        // Send to global channel
        messagingTemplate.convertAndSend("/topic/notifications/global", notification);
    }
}
