package com.rsdesk.ticket.scheduler;

import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.interaction.repository.InteractionRepository;
import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.enums.TicketStatus;
import com.rsdesk.ticket.repository.TicketRepository;
import com.rsdesk.ticket.service.SlaEscalationMailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SlaReminderScheduler {

    private final TicketRepository ticketRepository;
    private final InteractionRepository interactionRepository;
    private final SlaEscalationMailService mailService;


    // Runs every 5 minutes
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void sendSlaReminders() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderWindow = now.plusMinutes(30); // ⏰ 30 min before SLA

        List<Ticket> reminderTickets =
                ticketRepository.findAll().stream()
                        .filter(t ->
                                !t.isEscalated() &&
                                        !t.isSlaReminderSent() &&
                                        t.getStatus() != TicketStatus.CLOSED &&
                                        t.getSlaDueAt() != null &&
                                        t.getSlaDueAt().isAfter(now) &&
                                        t.getSlaDueAt().isBefore(reminderWindow)
                        )
                        .toList();

        for (Ticket ticket : reminderTickets) {

            ticket.setSlaReminderSent(true);

            Interaction interaction = Interaction.builder()
                    .ticket(ticket)
                    .channel("SYSTEM")
                    .message(
                            "⏰ SLA reminder: Ticket will breach at " +
                                    ticket.getSlaDueAt()
                    )
                    .createdBy("SYSTEM")
                    .build();


            mailService.sendSlaReminderMail(ticket.getId());

            interactionRepository.save(interaction);
            ticketRepository.save(ticket);

            System.out.println(
                    "📧 [MOCK REMINDER] SLA reminder sent for ticket " + ticket.getId()
            );
        }
    }
}
