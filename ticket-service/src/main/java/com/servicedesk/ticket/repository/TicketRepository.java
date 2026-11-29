package com.servicedesk.ticket.repository;

import com.servicedesk.ticket.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data generates the implementation at runtime
 * (save, findById, findAll, delete, paging, ...).
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
