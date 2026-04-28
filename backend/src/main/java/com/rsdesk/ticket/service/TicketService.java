package com.rsdesk.ticket.service;

import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.interaction.repository.InteractionRepository;
import com.rsdesk.notification.ws.AdminCounterService;
import com.rsdesk.notification.ws.AdminWsNotifier;
import com.rsdesk.notification.ws.TicketWsNotifier;
import com.rsdesk.ticket.entity.Ticket;
import com.rsdesk.ticket.entity.TicketComment;
import com.rsdesk.ticket.enums.TicketPriority;
import com.rsdesk.ticket.enums.TicketSource;
import com.rsdesk.ticket.enums.TicketStatus;
import com.rsdesk.ticket.repository.TicketCommentRepository;
import com.rsdesk.ticket.repository.TicketRepository;
import com.rsdesk.ticket.repository.TicketStatusHistoryRepository;
import com.rsdesk.user.entity.User;
import com.rsdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageImpl;



import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketStatusHistoryRepository ticketStatusHistoryRepository;
    private final InteractionRepository interactionRepository;
   // private final TicketRepository ticketRepository;
    private final TicketCommentRepository ticketCommentRepository;

    private final TicketWsNotifier ticketWsNotifier;
    private final AdminCounterService adminCounterService;
    private final AdminWsNotifier adminWsNotifier;







    public Ticket createTicket(
            String subject,
            String description,
            TicketPriority priority,
            TicketSource source,
            String agentEmail
    ) {

        log.info("🛠 Creating ticket | agentEmail={}", agentEmail);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = auth.getName();

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        User agent;
        log.info("🔥 CREATE TICKET HIT BY {}", loggedInEmail);

        if (isAdmin) {

            if (agentEmail == null || agentEmail.isBlank()) {
                throw new RuntimeException("Agent must be assigned");
            }

            agent = userRepository.findByEmail(agentEmail)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));

        } else {

            // 🔥 AGENT auto assign to self
            agent = userRepository.findByEmail(loggedInEmail)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));
        }

        Ticket ticket = Ticket.builder()
                .subject(subject)
                .description(description)
                .priority(priority)
                .source(source)
                .assignedAgent(agent)
                .status(TicketStatus.OPEN)
                .slaDueAt(calculateSlaDueAt(priority))
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("💾 Ticket saved | ticketId={}", savedTicket.getId());

        // 🔥 ONLY ONE NOTIFICATION MECHANISM
        if (agent != null) {
            log.info("📡 Sending WS notification to agent={}", agent.getEmail());


                ticketWsNotifier.notifyAgent(
                        agent.getEmail(),
                        savedTicket.getId(),
                        savedTicket.getSubject()
                );
            }

// 🔥 ADMIN COUNTERS
            adminCounterService.publishAdminCounters();


        return savedTicket;
    }



    // ✅ FETCH ALL TICKETS
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }



    public List<Ticket> getTicketsByAgent(User agent) {
        return ticketRepository.findByAssignedAgent(agent);
    }

    // ✅ CHANGE STATUS (POINT 2 IMPLEMENTED HERE)
    public Ticket changeStatus(Long ticketId, TicketStatus nextStatus) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        validateStatusChange(ticket.getStatus(), nextStatus);

        ticket.setStatus(nextStatus);
        return ticketRepository.save(ticket);
    }

    public Ticket getTicketById(Long id, String email, String role) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // ADMIN can access any ticket
        if ("ADMIN".equals(role)) {
            return ticket;
        }

        // AGENT can access only assigned tickets
        if ("AGENT".equals(role)) {

            if (ticket.getAssignedAgent() == null ||
                    !ticket.getAssignedAgent().getEmail().equals(email)) {

                throw new RuntimeException("Unauthorized access");
            }

            return ticket;
        }

        throw new RuntimeException("Unauthorized role");
    }

    // ✅ STATUS FLOW RULES
    public void validateStatusChange(TicketStatus current, TicketStatus next) {

        if (current == TicketStatus.CLOSED) {
            throw new IllegalStateException("Closed ticket cannot be changed");
        }

        switch (current) {
            case OPEN -> {
                if (!(next == TicketStatus.IN_PROGRESS || next == TicketStatus.ON_HOLD)) {
                    throw new IllegalStateException("Invalid transition from OPEN");
                }
            }
            case IN_PROGRESS -> {
                if (!(next == TicketStatus.ON_HOLD || next == TicketStatus.RESOLVED)) {
                    throw new IllegalStateException("Invalid transition from IN_PROGRESS");
                }
            }
            case ON_HOLD -> {
                if (next != TicketStatus.IN_PROGRESS) {
                    throw new IllegalStateException("Invalid transition from ON_HOLD");
                }
            }
            case RESOLVED -> {
                if (!(next == TicketStatus.CLOSED || next == TicketStatus.IN_PROGRESS)) {
                    throw new IllegalStateException("Invalid transition from RESOLVED");
                }
            }
        }
    }

    @Transactional
    public Ticket updateStatus(
            Long ticketId,
            TicketStatus newStatus,
            String userEmail
    ) {
        log.info("🔥 updateStatus called | ticketId={} | newStatus={}", ticketId, newStatus);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        TicketStatus currentStatus = ticket.getStatus();

        // 1️⃣ Validate status flow
        validateStatusChange(currentStatus, newStatus);

        // 2️⃣ Get authentication safely
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Unauthorized");
        }

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isAgent = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));

        // 3️⃣ Role-based ownership check
        if (isAgent) {
            if (ticket.getAssignedAgent() == null ||
                    !ticket.getAssignedAgent().getEmail().equals(userEmail)) {
                throw new RuntimeException("Agent not allowed to update this ticket");
            }
        }

        if (!isAdmin && !isAgent) {
            throw new RuntimeException("Unauthorized role");
        }

        // 4️⃣ Update status
        ticket.setStatus(newStatus);

        String oldStatus = currentStatus.name();
        String updatedStatus = newStatus.name();

        if (ticket.getAssignedAgent() != null) {
            ticketWsNotifier.notifyTicketStatusToAgent(
                    ticket.getAssignedAgent().getEmail(),
                    ticket.getId(),
                    oldStatus,
                    updatedStatus
            );
        }

// 🔥 Admin dashboard gets everything
        ticketWsNotifier.broadcastTicketStatus(
                ticket.getId(),
                oldStatus,
                updatedStatus
        );




        // 5️⃣ Save interaction (EMAIL preserved)
        Interaction interaction = Interaction.builder()
                .ticket(ticket)
                .channel("SYSTEM")
                .message(
                        "Status changed from " + currentStatus +
                                " to " + newStatus +
                                " by " + userEmail
                )
                .createdBy(userEmail)
                .build();

        interactionRepository.save(interaction);

        // 🔥 Admin counters update
        // after status change + saves
        adminCounterService.publishAdminCounters();



        return ticketRepository.save(ticket);
    }



    public void validateRoleBasedStatusChange(
            TicketStatus current,
            TicketStatus next,
            String role
    ) {

        if ("ADMIN".equals(role)) {
            return; // Admin can do anything valid
        }

        if ("AGENT".equals(role)) {
            if (
                    (current == TicketStatus.OPEN && next == TicketStatus.IN_PROGRESS) ||
                            (current == TicketStatus.IN_PROGRESS && next == TicketStatus.RESOLVED)
            ) {
                return;
            }
            throw new IllegalStateException("Agent not allowed to perform this transition");
        }

        throw new IllegalStateException("Role not allowed to change ticket status");
    }


    public List<Ticket> getTicketsForLoggedInUser(String email, String role) {

        if ("ADMIN".equals(role)) {
            return ticketRepository.findAll();
        }

        if ("AGENT".equals(role)) {
            User agent = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));

            return ticketRepository.findByAssignedAgent(agent);
        }

        throw new RuntimeException("Unauthorized role");
    }

    private LocalDateTime calculateSlaDueAt(TicketPriority priority) {

        return switch (priority) {
            case LOW -> LocalDateTime.now().plusHours(48);
            case MEDIUM -> LocalDateTime.now().plusHours(24);
            case HIGH -> LocalDateTime.now().plusHours(8);
            case CRITICAL -> LocalDateTime.now().plusHours(2);
        };
    }


    @Transactional
    public TicketComment addComment(
            Long ticketId,
            String message,
            String userEmail,
            String role
    ) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // AGENT ownership check
        if ("AGENT".equals(role)) {
            if (ticket.getAssignedAgent() == null ||
                    !ticket.getAssignedAgent().getEmail().equals(userEmail)) {
                throw new RuntimeException("Agent not allowed to comment");
            }
        }

        TicketComment comment = TicketComment.builder()
                .ticket(ticket)
                .message(message)
                .commentedBy(userEmail) // ✅ correct field
                .role(role)
                .build();

        // 🔥 WS notify assigned agent
        if (ticket.getAssignedAgent() != null) {
            ticketWsNotifier.notifyCommentAdded(
                    ticket.getAssignedAgent().getEmail(),
                    ticket.getId(),
                    message,
                    userEmail,
                    role
            );
        }


        return ticketCommentRepository.save(comment);
    }

    public List<TicketComment> getComments(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        return ticketCommentRepository.findByTicketOrderByCreatedAtAsc(ticket);
    }

    public Page<Ticket> getTicketsPaginated(
            String email,
            String role,
            int page,
            int size,
            String sortBy,
            String direction,
            TicketStatus status,
            TicketPriority priority,
            Boolean escalated
    ) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Ticket> tickets;

        if ("ADMIN".equals(role)) {
            tickets = ticketRepository.findAll(pageable);
        } else if ("AGENT".equals(role)) {
            User agent = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));

            tickets = ticketRepository.findByAssignedAgent(agent, pageable);
        } else {
            throw new RuntimeException("Unauthorized role");
        }

        // 🔍 In-memory filtering (safe for now)
        List<Ticket> filtered = tickets.getContent().stream()
                .filter(ticket ->
                        (status == null || ticket.getStatus() == status) &&
                                (priority == null || ticket.getPriority() == priority) &&
                                (escalated == null || ticket.isEscalated() == escalated)
                )
                .toList();

        return new PageImpl<>(
                filtered,
                tickets.getPageable(),
                filtered.size()

        );

    }


    public Page<Ticket> searchTickets(
            String email,
            String role,
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        if ("ADMIN".equals(role)) {
            return ticketRepository
                    .findBySubjectContainingIgnoreCase(keyword, pageable);
        }

        if ("AGENT".equals(role)) {
            User agent = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));

            return ticketRepository
                    .findByAssignedAgentAndSubjectContainingIgnoreCase(
                            agent,
                            keyword,
                            pageable
                    );
        }

        throw new RuntimeException("Unauthorized role");
    }






}
