package com.servicedesk.ticket.service;

import com.servicedesk.ticket.domain.Ticket;
import com.servicedesk.ticket.domain.TicketPriority;
import com.servicedesk.ticket.domain.TicketStatus;
import com.servicedesk.ticket.dto.CreateTicketRequest;
import com.servicedesk.ticket.dto.TicketResponse;
import com.servicedesk.ticket.exception.TicketNotFoundException;
import com.servicedesk.ticket.repository.TicketRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pure unit tests: no Spring context, no database.
 * The repository is replaced by a Mockito mock.
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("saves a new ticket with status OPEN and returns it")
        void savesTicketWithOpenStatus() {
            var request = new CreateTicketRequest("Printer offline", "Floor 3 printer", TicketPriority.MEDIUM);
            when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
                Ticket saved = invocation.getArgument(0);
                ReflectionTestUtils.setField(saved, "id", 1L);
                return saved;
            });

            TicketResponse response = ticketService.create(request);

            ArgumentCaptor<Ticket> captor = ArgumentCaptor.forClass(Ticket.class);
            verify(ticketRepository).save(captor.capture());
            Ticket persisted = captor.getValue();
            assertThat(persisted.getTitle()).isEqualTo("Printer offline");
            assertThat(persisted.getDescription()).isEqualTo("Floor 3 printer");
            assertThat(persisted.getPriority()).isEqualTo(TicketPriority.MEDIUM);
            assertThat(persisted.getStatus()).isEqualTo(TicketStatus.OPEN);

            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.status()).isEqualTo(TicketStatus.OPEN);
        }
    }

    @Nested
    @DisplayName("getById")
    class GetById {

        @Test
        @DisplayName("returns the ticket when it exists")
        void returnsExistingTicket() {
            Ticket ticket = ticketWithId(7L, "VPN not connecting", TicketPriority.HIGH);
            when(ticketRepository.findById(7L)).thenReturn(Optional.of(ticket));

            TicketResponse response = ticketService.getById(7L);

            assertThat(response.id()).isEqualTo(7L);
            assertThat(response.title()).isEqualTo("VPN not connecting");
            assertThat(response.priority()).isEqualTo(TicketPriority.HIGH);
        }

        @Test
        @DisplayName("throws TicketNotFoundException when the ticket does not exist")
        void throwsWhenMissing() {
            when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> ticketService.getById(99L))
                    .isInstanceOf(TicketNotFoundException.class)
                    .hasMessage("Ticket 99 not found");
        }
    }

    @Nested
    @DisplayName("getAll")
    class GetAll {

        @Test
        @DisplayName("maps every ticket to a response")
        void mapsAllTickets() {
            when(ticketRepository.findAll()).thenReturn(List.of(
                    ticketWithId(1L, "First", TicketPriority.LOW),
                    ticketWithId(2L, "Second", TicketPriority.CRITICAL)
            ));

            List<TicketResponse> responses = ticketService.getAll();

            assertThat(responses)
                    .extracting(TicketResponse::id, TicketResponse::title)
                    .containsExactly(
                            tuple(1L, "First"),
                            tuple(2L, "Second")
                    );
        }
    }

    private static Ticket ticketWithId(Long id, String title, TicketPriority priority) {
        Ticket ticket = new Ticket(title, null, priority);
        ReflectionTestUtils.setField(ticket, "id", id);
        return ticket;
    }
}
