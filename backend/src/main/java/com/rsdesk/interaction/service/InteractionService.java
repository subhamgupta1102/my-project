package com.rsdesk.interaction.service;

import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.interaction.repository.InteractionRepository;
import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InteractionService {

    private final InteractionRepository interactionRepository;
    private final TicketRepository ticketRepository;

    public Interaction addInteraction(
            Long ticketId,
            String message,
            String channel,
            String userEmail
    ) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        Interaction interaction = Interaction.builder()
                .ticket(ticket)
                .message(message)
                .channel(channel)
                .createdBy(userEmail)
                .createdAt(LocalDateTime.now())
                .build();

        return interactionRepository.save(interaction);
    }

    public List<Interaction> getTicketInteractions(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        return interactionRepository.findByTicketOrderByCreatedAtAsc(ticket);
    }
}
