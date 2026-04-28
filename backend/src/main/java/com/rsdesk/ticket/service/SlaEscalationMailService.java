package com.rsdesk.ticket.service;

import com.rsdesk.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SlaEscalationMailService {

    private final EmailService emailService;

    public void sendSlaBreachMail(Long ticketId) {
        emailService.sendSlaBreachMail(ticketId);
    }

    public void sendSlaReminderMail(Long ticketId) {
        emailService.sendSlaReminderMail(ticketId);
    }
}
