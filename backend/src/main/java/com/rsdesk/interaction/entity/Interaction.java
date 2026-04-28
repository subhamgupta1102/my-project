package com.rsdesk.interaction.entity;

import com.rsdesk.ticket.entity.Ticket;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rsd_interactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(nullable = false)
    private String channel; // WEB, EMAIL, PHONE, SYSTEM

    @Column(name = "created_by", nullable = false)
    private String createdBy; // email

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
