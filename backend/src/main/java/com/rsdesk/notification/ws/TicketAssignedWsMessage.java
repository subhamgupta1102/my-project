package com.rsdesk.notification.ws;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TicketAssignedWsMessage {
    private Long ticketId;
    private String subject;
}
