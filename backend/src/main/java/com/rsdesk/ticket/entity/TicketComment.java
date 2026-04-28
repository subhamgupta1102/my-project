package com.rsdesk.ticket.entity;

import com.rsdesk.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rsd_ticket_comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketComment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false)
    private String commentedBy; // email (business)

    @Column(nullable = false)
    private String role; // ADMIN / AGENT / CUSTOMER
}
