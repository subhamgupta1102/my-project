package com.rsdesk.interaction.repository;

import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteractionRepository
        extends JpaRepository<Interaction, Long> {

    List<Interaction> findByTicketOrderByCreatedAtAsc(Ticket ticket);
}
