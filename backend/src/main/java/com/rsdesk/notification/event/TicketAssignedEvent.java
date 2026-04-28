package com.rsdesk.notification.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TicketAssignedEvent {

    private final Long ticketId;
    private final String ticketSubject;
    private final String agentEmail;
}
