package com.rsdesk.ticket.repository;

import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.entity.TicketStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketStatusHistoryRepository
        extends JpaRepository<TicketStatusHistory, Long> {

    List<TicketStatusHistory> findByTicketOrderByChangedAtAsc(Ticket ticket);
}
