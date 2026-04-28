package com.rsdesk.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationMessage {

    private String type;     // TICKET_ASSIGNED, STATUS_CHANGED
    private String message;  // readable text
    private Long ticketId;
}
