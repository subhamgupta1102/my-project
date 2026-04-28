package com.rsdesk.notification.ws;

import com.rsdesk.notification.dto.AdminCounterWsMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminWsNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendCounters(AdminCounterWsMessage counters) {

        messagingTemplate.convertAndSend(
                "/topic/admin-counters",
                counters
        );
    }
}
