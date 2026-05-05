package com.example.ticketmanagementservice.controller;

import com.example.ticketmanagementservice.client.RoutesServiceClient;
import com.example.ticketmanagementservice.domain.Ticket;
import com.example.ticketmanagementservice.api.ApiExceptionHandler;
import com.example.ticketmanagementservice.repository.TicketRepository;
import com.example.ticketmanagementservice.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketController.class)
@Import({TicketService.class, ApiExceptionHandler.class})
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TicketRepository ticketRepository;

    @MockBean
    private RoutesServiceClient routesServiceClient;

    @Test
    void createTicketShouldReturnCreated() throws Exception {
        UUID userId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID tripId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID ticketId = UUID.fromString("33333333-3333-3333-3333-333333333333");

        when(routesServiceClient.tripExists(tripId)).thenReturn(true);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket ticket = invocation.getArgument(0);
            ticket.setId(ticketId);
            ticket.setCreatedAt(LocalDateTime.parse("2030-01-01T10:00:00"));
            return ticket;
        });

        String requestBody = """
                {
                  "userId": "11111111-1111-1111-1111-111111111111",
                  "tripId": "22222222-2222-2222-2222-222222222222"
                }
                """;

        mockMvc.perform(post("/tickets")
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BOOKED"))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.tripId").value(tripId.toString()));
    }

    @Test
    void createTicketShouldReturnNotFoundWhenTripIsMissing() throws Exception {
        UUID tripId = UUID.fromString("44444444-4444-4444-4444-444444444444");

        when(routesServiceClient.tripExists(tripId))
                .thenThrow(new com.example.ticketmanagementservice.exception.ResourceNotFoundException("Trip not found: " + tripId));

        String requestBody = """
                {
                  "userId": "11111111-1111-1111-1111-111111111111",
                  "tripId": "44444444-4444-4444-4444-444444444444"
                }
                """;

        mockMvc.perform(post("/tickets")
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }
}