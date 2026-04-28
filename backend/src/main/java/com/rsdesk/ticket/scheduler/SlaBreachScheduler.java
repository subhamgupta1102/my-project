package com.rsdesk.ticket.scheduler;

import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.interaction.repository.InteractionRepository;
import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.enums.EscalationLevel;
import com.rsdesk.ticket.enums.TicketStatus;
import com.rsdesk.ticket.repository.TicketRepository;
import com.rsdesk.ticket.service.SlaEscalationMailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.rsdesk.notification.ws.TicketWsNotifier;


import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SlaBreachScheduler {

    private final TicketRepository ticketRepository;
    private final InteractionRepository interactionRepository;
    private static final String DEFAULT_ESCALATION_EMAIL = "hewhoremaains@gmail.com";
    private final SlaEscalationMailService slaEscalationMailService;

    private final SlaEscalationMailService mailService;
    private final TicketWsNotifier ticketWsNotifier;






    // Runs every 5 minutes
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void checkSlaBreaches() {

        List<Ticket> breachedTickets =
                ticketRepository.findByEscalatedFalseAndStatusNotAndSlaDueAtBefore(
                        TicketStatus.CLOSED,
                        LocalDateTime.now()
                );

        for (Ticket ticket : breachedTickets) {

            ticket.setEscalated(true);
            ticket.setEscalationLevel(EscalationLevel.LEVEL_1);
            // 🔥 REAL-TIME ADMIN ALERT
            ticketWsNotifier.broadcastSlaBreach(
                    ticket.getId(),
                    ticket.getSubject(),
                    ticket.getPriority().name(),
                    ticket.getSlaDueAt()
            );

            slaEscalationMailService.sendSlaBreachMail(ticket.getId());
            mailService.sendSlaBreachMail(ticket.getId());


            Interaction interaction = Interaction.builder()
                    .ticket(ticket)
                    .channel("SYSTEM")
                    .message(
                            "SLA breached. Ticket escalated to LEVEL_1. " +
                                    "Notification sent to " + DEFAULT_ESCALATION_EMAIL
                    )
                    .createdBy("SYSTEM")
                    .build();


            interactionRepository.save(interaction);
            ticketRepository.save(ticket);
        }
    }
}
