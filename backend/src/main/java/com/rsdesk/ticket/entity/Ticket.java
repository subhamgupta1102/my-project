package com.rsdesk.ticket.entity;

import com.rsdesk.common.entity.BaseEntity;
import com.rsdesk.ticket.enums.*;
import com.rsdesk.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rsd_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String subject;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketSource source;

    @ManyToOne
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    // 🔵 SLA fields
    @Column(name = "sla_due_at")
    private LocalDateTime slaDueAt;

    @Column(nullable = false)
    private boolean escalated = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "escalation_level")
    private EscalationLevel escalationLevel = null;

    @Column(name = "sla_reminder_sent", nullable = false)
    private boolean slaReminderSent = false;
}
