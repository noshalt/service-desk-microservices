package com.servicedesk.ticket.service;

import com.servicedesk.ticket.domain.Ticket;
import com.servicedesk.ticket.dto.CreateTicketRequest;
import com.servicedesk.ticket.dto.TicketResponse;
import com.servicedesk.ticket.exception.TicketNotFoundException;
import com.servicedesk.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        Ticket ticket = new Ticket(request.title(), request.description(), request.priority());
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    public TicketResponse getById(Long id) {
        return ticketRepository.findById(id)
                .map(TicketResponse::from)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    public List<TicketResponse> getAll() {
        return ticketRepository.findAll().stream()
                .map(TicketResponse::from)
                .toList();
    }
}
