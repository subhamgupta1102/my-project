package com.rsdesk.websocket.controller;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TestWsController {

    private final SimpMessagingTemplate messagingTemplate;

    public TestWsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/test-ws")
    public void testWebSocket() {

        System.out.println("🔥 /test-ws HIT");

        messagingTemplate.convertAndSend(
                "/topic/test",
                "Hello WebSocket from Spring Boot 🚀"
        );
    }
}
