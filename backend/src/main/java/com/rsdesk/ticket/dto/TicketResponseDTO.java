package com.rsdesk.ticket.dto;

import com.rsdesk.ticket.enums.TicketPriority;
import com.rsdesk.ticket.enums.TicketStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TicketResponseDTO {

    private Long id;
    private String subject;
    private String description;
    private TicketStatus status;
    private TicketPriority priority;
    private String assignedAgentEmail;
    private LocalDateTime createdAt;
}
