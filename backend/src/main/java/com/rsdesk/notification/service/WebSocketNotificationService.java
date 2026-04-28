package com.rsdesk.notification.service;

import com.rsdesk.notification.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendToUser(String email, NotificationMessage message) {

        log.info("📡 Sending WS notification to agent={}", email);

        messagingTemplate.convertAndSendToUser(
                email,
                "/queue/notifications",
                message
        );
    }
}

