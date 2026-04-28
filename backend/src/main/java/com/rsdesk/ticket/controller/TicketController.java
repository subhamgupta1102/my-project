package com.rsdesk.ticket.controller;

import com.rsdesk.common.dto.ApiResponse;
import com.rsdesk.interaction.service.InteractionService;
import com.rsdesk.ticket.dto.CreateTicketRequest;
import com.rsdesk.ticket.dto.TicketResponseDTO;
import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.entity.TicketAttachment;
import com.rsdesk.ticket.entity.TicketComment;
import com.rsdesk.ticket.enums.TicketPriority;
import com.rsdesk.ticket.enums.TicketStatus;
import com.rsdesk.ticket.mapper.TicketMapper;
import com.rsdesk.ticket.repository.TicketAttachmentRepository;
import com.rsdesk.ticket.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import com.rsdesk.ticket.service.TicketAttachmentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import lombok.extern.slf4j.Slf4j;



import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;


import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final InteractionService interactionService;
    private final TicketAttachmentService attachmentService;
    private final TicketAttachmentRepository ticketAttachmentRepository;



   /* @PostMapping
    public Ticket createTicket(@RequestBody CreateTicketRequest request) {
        return ticketService.createTicket(
                request.getSubject(),
                request.getDescription(),
                request.getPriority(),
                request.getSource(),
                request.getAssignedAgentEmail()
        );
    }*/

   /* @PostMapping
    public ApiResponse<TicketResponseDTO> createTicket(
            @Valid @RequestBody CreateTicketRequest request
    ) {
        Ticket ticket = ticketService.createTicket(
                request.getSubject(),
                request.getDescription(),
                request.getPriority(),
                request.getSource(),
                request.getAssignedAgentEmail()
        );

        return ApiResponse.success(
                TicketMapper.toDto(ticket)
        );
    }*/

    @PostMapping
    public ApiResponse<Long> createTicket(@Valid @RequestBody CreateTicketRequest request) {

        log.info("➡️ CREATE TICKET request received | subject='{}' | priority={} | agent={}",
                request.getSubject(),
                request.getPriority(),
                request.getAssignedAgentEmail()
        );
        Ticket ticket = ticketService.createTicket(
                request.getSubject(),
                request.getDescription(),
                request.getPriority(),
                request.getSource(),
                request.getAssignedAgentEmail()
        );

        log.info("✅ Ticket created successfully | ticketId={}", ticket.getId());
        return ApiResponse.success(ticket.getId());
    }






    @GetMapping
    public ApiResponse<List<TicketResponseDTO>> getAllTickets(
            Authentication authentication
    ) {
        String email = authentication.getName();
        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        return ApiResponse.success(
                ticketService.getTicketsForLoggedInUser(email, role)
                        .stream()
                        .map(TicketMapper::toDto)
                        .toList()
        );
    }


    @GetMapping("/{id}")
    public ApiResponse<TicketResponseDTO> getTicketById(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String email = authentication.getName();
        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        Ticket ticket = ticketService.getTicketById(id, email, role);

        return ApiResponse.success(
                TicketMapper.toDto(ticket)
        );
    }



    @PutMapping("/{id}/status")
    public ApiResponse<Ticket> updateStatus(
            @PathVariable Long id,
            @RequestParam TicketStatus status,
            Authentication authentication
    ) {
        Ticket updated = ticketService.updateStatus(
                id,
                status,
                authentication.getName()
        );

        return ApiResponse.success(updated);
    }


    @GetMapping("/{id}/interactions")
    public ApiResponse<List<?>> getTicketInteractions(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ApiResponse.success(
                interactionService.getTicketInteractions(id)
        );
    }


    @PostMapping("/{id}/comments")
    public ApiResponse<TicketComment> addComment(
            @PathVariable Long id,
            @RequestBody String message,
            Authentication auth
    ) {
        String email = auth.getName();
        String role = auth.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        return ApiResponse.success(
                ticketService.addComment(id, message, email, role)
        );
    }


    @GetMapping("/{id}/comments")
    public ApiResponse<List<TicketComment>> getComments(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ApiResponse.success(
                ticketService.getComments(id)
        );
    }




    @PostMapping("/{id}/attachments")
    public ApiResponse<TicketAttachment> uploadAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Authentication auth
    ) throws IOException {

        return ApiResponse.success(
                attachmentService.upload(id, file, auth.getName())
        );
    }


    @GetMapping("/{id}/attachments")
    public ApiResponse<List<TicketAttachment>> listAttachments(
            @PathVariable Long id
    ) {
        return ApiResponse.success(
                attachmentService.getAttachments(id)
        );
    }


    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long attachmentId
    ) throws IOException {

        // 1️⃣ Fetch attachment from DB
        TicketAttachment attachment = ticketAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        // 2️⃣ Load file from disk
        Path filePath = Paths.get(attachment.getFilePath());
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            throw new RuntimeException("File not found on disk");
        }

        // 3️⃣ Safe content-type handling
        String contentType = attachment.getFileType();
        if (contentType == null || !contentType.contains("/")) {
            contentType = "application/octet-stream";
        }

        // 4️⃣ Return file
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getFileName() + "\""
                )
                .body(resource);
    }


    @DeleteMapping("/attachments/{attachmentId}")
    public ApiResponse<String> deleteAttachment(
            @PathVariable Long attachmentId,
            Authentication auth
    ) {
        attachmentService.deleteAttachment(
                attachmentId,
                auth.getName(),
                auth.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
                        .replace("ROLE_", "")
        );

        return ApiResponse.success("Attachment deleted successfully");
    }


    @GetMapping("/paged")
    public ApiResponse<Page<TicketResponseDTO>> getTicketsPaged(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) Boolean escalated
    ) {
        String email = authentication.getName();
        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        return ApiResponse.success(
                ticketService.getTicketsPaginated(
                        email,
                        role,
                        page,
                        size,
                        sortBy,
                        direction,
                        status,
                        priority,
                        escalated
                ).map(TicketMapper::toDto)
        );
    }




    @GetMapping("/search")
    public ApiResponse<Page<TicketResponseDTO>> searchTickets(
            Authentication authentication,
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        String email = authentication.getName();
        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        return ApiResponse.success(
                ticketService.searchTickets(
                        email,
                        role,
                        q,
                        page,
                        size,
                        sortBy,
                        direction
                ).map(TicketMapper::toDto)
        );
    }

















}
