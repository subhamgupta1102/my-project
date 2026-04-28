package com.rsdesk.ticket.repository;

import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketCommentRepository
        extends JpaRepository<TicketComment, Long> {

    List<TicketComment> findByTicketOrderByCreatedAtAsc(Ticket ticket);
}
