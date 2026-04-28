package com.rsdesk.ticket.mapper;

import com.rsdesk.ticket.dto.TicketResponseDTO;
import com.rsdesk.ticket.entity.Ticket;

public class TicketMapper {

    public static TicketResponseDTO toDto(Ticket ticket) {
        TicketResponseDTO dto = new TicketResponseDTO();
        dto.setId(ticket.getId());
        dto.setSubject(ticket.getSubject());
        dto.setDescription(ticket.getDescription());
        dto.setStatus(ticket.getStatus());
        dto.setPriority(ticket.getPriority());
        dto.setCreatedAt(ticket.getCreatedAt());

        if (ticket.getAssignedAgent() != null) {
            dto.setAssignedAgentEmail(ticket.getAssignedAgent().getEmail());
        }

        return dto;
    }

//    public static TicketResponseDTO toListDto(Ticket ticket) {
//        TicketListResponseDTO dto = new TicketListResponseDTO();
//        dto.setId(ticket.getId());
//        dto.setSubject(ticket.getSubject());
//        dto.setStatus(ticket.getStatus());
//        dto.setPriority(ticket.getPriority());
//        dto.setEscalated(ticket.getEscalationLevel() != null
//                && !ticket.getEscalationLevel().name().equals("NONE"));
//        dto.setCreatedAt(ticket.getCreatedAt());
//        return dto;
//    }


}
