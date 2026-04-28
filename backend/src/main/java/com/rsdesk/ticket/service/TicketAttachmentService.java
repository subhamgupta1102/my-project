package com.rsdesk.ticket.service;


import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.interaction.repository.InteractionRepository;
import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.entity.TicketAttachment;
import com.rsdesk.ticket.repository.TicketAttachmentRepository;
import com.rsdesk.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketAttachmentService {

    private final TicketRepository ticketRepository;
    private final TicketAttachmentRepository attachmentRepository;
    private final InteractionRepository interactionRepository;

    private static final String BASE_DIR = "uploads/tickets";

    @Transactional
    public TicketAttachment upload(
            Long ticketId,
            MultipartFile file,
            String userEmail
    ) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Create directory: uploads/tickets/{ticketId}
        Path ticketDir = Paths.get(BASE_DIR, ticketId.toString());

        if (!Files.exists(ticketDir)) {
            Files.createDirectories(ticketDir);
        }

        // Safe filename
        String originalName = file.getOriginalFilename();

        if (originalName == null) {
            throw new RuntimeException("Invalid file name");
        }

        String cleanFileName = Paths.get(originalName)
                .getFileName()
                .toString();

        // 🔥 Avoid file collision using timestamp
        String fileName = java.util.UUID.randomUUID() + "_" + cleanFileName;

        Path filePath = ticketDir.resolve(fileName);

        Files.copy(
                file.getInputStream(),
                filePath,
                StandardCopyOption.REPLACE_EXISTING
        );

        System.out.println("File stored at: " + filePath);

        TicketAttachment attachment = TicketAttachment.builder()
                .ticket(ticket)
                .fileName(fileName)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .filePath(filePath.toString())
                .uploadedBy(userEmail)
                .build();

        return attachmentRepository.save(attachment);
    }

    public List<TicketAttachment> getAttachments(Long ticketId) {
        return attachmentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }


    @Transactional
    public void deleteAttachment(
            Long attachmentId,
            String userEmail,
            String role
    ) {
        TicketAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        // 🔐 Permission check
        if ("AGENT".equals(role)) {
            if (!attachment.getUploadedBy().equals(userEmail)) {
                throw new RuntimeException("Agent not allowed to delete this attachment");
            }
        } else if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Unauthorized role");
        }

        // 🗑️ Delete file from disk
        Path path = Paths.get(attachment.getFilePath());
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file from disk");
        }

        // 🧾 Log interaction
        Interaction interaction = Interaction.builder()
                .ticket(attachment.getTicket())
                .channel("SYSTEM")
                .message(
                        "Attachment deleted: " + attachment.getFileName() +
                                " by " + userEmail
                )
                .createdBy(userEmail)
                .build();

        interactionRepository.save(interaction);

        // 🗑️ Delete DB record
        attachmentRepository.delete(attachment);
    }

}

