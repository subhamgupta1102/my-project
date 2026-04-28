package com.rsdesk.notification.ws;

import com.rsdesk.notification.dto.AdminCounterWsMessage;
import com.rsdesk.ticket.enums.TicketStatus;
import com.rsdesk.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCounterService {

    private final TicketRepository ticketRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void publishAdminCounters() {

        AdminCounterWsMessage msg = new AdminCounterWsMessage(
                ticketRepository.count(),
                ticketRepository.countByStatus(TicketStatus.OPEN),
                ticketRepository.countByStatus(TicketStatus.IN_PROGRESS),
                ticketRepository.countByStatus(TicketStatus.RESOLVED),
                ticketRepository.countByStatus(TicketStatus.CLOSED)
        );

        log.info("📊 WS ADMIN COUNTERS => {}", msg);

        messagingTemplate.convertAndSend(
                "/topic/admin-counters",
                msg
        );
    }
}
