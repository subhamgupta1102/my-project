package com.rsdesk.notification.listener;

import com.rsdesk.notification.event.TicketAssignedEvent;
import com.rsdesk.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketNotificationListener {

    private final EmailService emailService;

    @Async
    @EventListener
    public void handleTicketAssigned(TicketAssignedEvent event) {
        try {
            log.info("📨 TicketAssignedEvent received | ticketId={} | agent={}",
                    event.getTicketId(), event.getAgentEmail());

            emailService.sendTicketAssignedMail(
                    event.getAgentEmail(),
                    event.getTicketId(),
                    event.getTicketSubject()
            );

            log.info("✅ Assignment email sent | ticketId={}", event.getTicketId());

        } catch (Exception e) {
            log.error("❌ Email sending failed | ticketId={} | error={}",
                    event.getTicketId(), e.getMessage(), e);
        }
    }


}

