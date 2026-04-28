package com.rsdesk.ticket.repository;

import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.enums.TicketStatus;
import com.rsdesk.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Page<Ticket> findByAssignedAgent(User agent, Pageable pageable);

    List<Ticket> findByAssignedAgent(User agent);

    List<Ticket> findByEscalatedFalseAndStatusNotAndSlaDueAtBefore(
            TicketStatus status,
            LocalDateTime time
    );

    Page<Ticket> findBySubjectContainingIgnoreCase(
            String keyword,
            Pageable pageable
    );

    Page<Ticket> findByAssignedAgentAndSubjectContainingIgnoreCase(
            User agent,
            String keyword,
            Pageable pageable
    );

    long countByStatus(TicketStatus status);


}


