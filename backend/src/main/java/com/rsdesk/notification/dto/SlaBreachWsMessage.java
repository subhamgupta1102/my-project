package com.rsdesk.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class SlaBreachWsMessage {
    private Long ticketId;
    private String subject;
    private String priority;
    private LocalDateTime slaDueAt;
}
