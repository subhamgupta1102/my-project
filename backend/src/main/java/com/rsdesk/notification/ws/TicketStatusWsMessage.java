package com.rsdesk.notification.ws;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TicketStatusWsMessage {

    private Long ticketId;
    private String oldStatus;
    private String newStatus;
}
