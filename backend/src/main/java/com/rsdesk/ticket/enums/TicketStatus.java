package com.rsdesk.ticket.enums;

public enum TicketStatus {
    OPEN,           // Newly created
    IN_PROGRESS,    // Agent started working
    ON_HOLD,        // Waiting for customer / third party
    RESOLVED,       // Fix provided, waiting confirmation
    CLOSED          // Final state
}
