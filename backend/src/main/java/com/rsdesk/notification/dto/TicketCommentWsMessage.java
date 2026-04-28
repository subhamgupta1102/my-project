package com.rsdesk.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TicketCommentWsMessage {

    private Long ticketId;
    private String message;
    private String commentedBy;
    private String role;
    private LocalDateTime commentedAt;
}
