package com.rsdesk.notification.ws;

import com.rsdesk.notification.dto.SlaBreachWsMessage;
import com.rsdesk.notification.dto.TicketCommentWsMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
 @Slf4j
@Component
@RequiredArgsConstructor
public class TicketWsNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyAgent(String agentEmail, Long ticketId, String subject) {

        messagingTemplate.convertAndSendToUser(
                agentEmail,
                "/queue/notifications",
                "📩 New Ticket Assigned: #" + ticketId + " | " + subject
        );
    }

    public void notifyTicketStatusToAgent(
            String agentEmail,
            Long ticketId,
            String oldStatus,
            String newStatus
    ) {

        TicketStatusWsMessage msg =
                new TicketStatusWsMessage(ticketId, oldStatus, newStatus);

        messagingTemplate.convertAndSendToUser(
                agentEmail,
                "/queue/ticket-status",
                msg
        );
    }

    // 📢 ADMIN / DASHBOARD BROADCAST
    public void broadcastTicketStatus(
            Long ticketId,
            String oldStatus,
            String newStatus
    ) {

        TicketStatusWsMessage msg =
                new TicketStatusWsMessage(ticketId, oldStatus, newStatus);

        log.info("🚀 WS BROADCAST to /topic/ticket-status => {}", msg);

        messagingTemplate.convertAndSend(
                "/topic/ticket-status",
                msg
        );
    }



    public void notifyCommentAdded(
            String agentEmail,
            Long ticketId,
            String message,
            String commentedBy,
            String role
    ) {

        TicketCommentWsMessage wsMessage =
                new TicketCommentWsMessage(
                        ticketId,
                        message,
                        commentedBy,
                        role,
                            LocalDateTime.now()
                );

        messagingTemplate.convertAndSendToUser(
                agentEmail,
                "/queue/ticket-comments",
                wsMessage
        );
    }

     // ADMIN SLA BREACH ALERT
     public void broadcastSlaBreach(
             Long ticketId,
             String subject,
             String priority,
             LocalDateTime slaDueAt
     ) {
         messagingTemplate.convertAndSend(
                 "/topic/sla-breaches",
                 new SlaBreachWsMessage(
                         ticketId,
                         subject,
                         priority,
                         slaDueAt
                 )
         );
     }



 }
