package com.rsdesk.interaction.controller;

import com.rsdesk.interaction.entity.Interaction;
import com.rsdesk.interaction.service.InteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping
    public Interaction addInteraction(
            @PathVariable Long ticketId,
            @RequestParam String message,
            @RequestParam String channel,
            Authentication authentication
    ) {
        return interactionService.addInteraction(
                ticketId,
                message,
                channel,
                authentication.getName()
        );
    }

    @GetMapping
    public List<Interaction> getInteractions(@PathVariable Long ticketId) {
        return interactionService.getTicketInteractions(ticketId);
    }
}
