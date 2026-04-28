package com.rsdesk.notification.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    private static final String ESCALATION_EMAIL = "hewhoremaains@gmail.com";
    private static final String FROM = "hewhoremaains@gmail.com";

    // ✅ ADD THIS METHOD
    public void sendTicketAssignedMail(
            String agentEmail,
            Long ticketId,
            String ticketSubject
    ) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(agentEmail);
        mail.setFrom(FROM);
        mail.setSubject("📌 Ticket Assigned - #" + ticketId);
        mail.setText(
                "A new ticket has been assigned to you.\n\n" +
                        "Ticket ID: " + ticketId + "\n" +
                        "Subject: " + ticketSubject + "\n\n" +
                        "Please login to RSDESK to take action."
        );

        mailSender.send(mail);
    }
    public void sendSlaBreachMail(Long ticketId) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(ESCALATION_EMAIL);
        mail.setFrom(FROM);
        mail.setSubject("🚨 SLA Breach Alert - Ticket #" + ticketId);
        mail.setText(
                "SLA breached for Ticket ID: " + ticketId +
                        "\nPlease take immediate action."
        );

        mailSender.send(mail);
    }

    public void sendSlaReminderMail(Long ticketId) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(ESCALATION_EMAIL);
        mail.setFrom(FROM);
        mail.setSubject("⏰ SLA Reminder - Ticket #" + ticketId);
        mail.setText(
                "Reminder: SLA is about to breach for Ticket ID: " + ticketId
        );

        mailSender.send(mail);
    }
}
