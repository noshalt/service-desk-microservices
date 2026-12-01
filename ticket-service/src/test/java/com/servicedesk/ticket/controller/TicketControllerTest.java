package com.servicedesk.ticket.controller;

import com.servicedesk.ticket.domain.TicketPriority;
import com.servicedesk.ticket.domain.TicketStatus;
import com.servicedesk.ticket.dto.CreateTicketRequest;
import com.servicedesk.ticket.dto.TicketResponse;
import com.servicedesk.ticket.exception.TicketNotFoundException;
import com.servicedesk.ticket.service.TicketService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer slice test: loads only MVC infrastructure and TicketController.
 * No database, no service implementation (TicketService is a mock).
 */
@WebMvcTest(TicketController.class)
class TicketControllerTest {

    private static final Instant NOW = Instant.parse("2026-11-30T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService ticketService;

    @Test
    @DisplayName("POST /api/tickets returns 201 with Location header and body")
    void createReturns201() throws Exception {
        when(ticketService.create(any(CreateTicketRequest.class)))
                .thenReturn(response(1L, "Cannot log in"));

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Cannot log in",
                                  "description": "After password reset",
                                  "priority": "HIGH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/tickets/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    @DisplayName("POST /api/tickets with blank title returns 400 and never calls the service")
    void createWithBlankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "", "priority": "LOW" }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ticketService);
    }

    @Test
    @DisplayName("POST /api/tickets without priority returns 400")
    void createWithoutPriorityReturns400() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "Missing priority" }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ticketService);
    }

    @Test
    @DisplayName("GET /api/tickets/{id} returns 200 when the ticket exists")
    void getByIdReturns200() throws Exception {
        when(ticketService.getById(1L)).thenReturn(response(1L, "Cannot log in"));

        mockMvc.perform(get("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Cannot log in"));
    }

    @Test
    @DisplayName("GET /api/tickets/{id} returns 404 when the ticket does not exist")
    void getByIdReturns404() throws Exception {
        when(ticketService.getById(99L)).thenThrow(new TicketNotFoundException(99L));

        mockMvc.perform(get("/api/tickets/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/tickets returns all tickets")
    void getAllReturnsList() throws Exception {
        when(ticketService.getAll()).thenReturn(List.of(response(1L, "First"), response(2L, "Second")));

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].title").value("Second"));
    }

    private static TicketResponse response(Long id, String title) {
        return new TicketResponse(id, title, null, TicketStatus.OPEN, TicketPriority.HIGH, NOW, NOW);
    }
}
