package com.example.ticketmanagementservice.service;

import com.example.ticketmanagementservice.client.RoutesServiceClient;
import com.example.ticketmanagementservice.domain.Ticket;
import com.example.ticketmanagementservice.domain.TicketStatus;
import com.example.ticketmanagementservice.dto.CreateTicketRequest;
import com.example.ticketmanagementservice.dto.TicketResponse;
import com.example.ticketmanagementservice.dto.UpdateTicketRequest;
import com.example.ticketmanagementservice.exception.ResourceNotFoundException;
import com.example.ticketmanagementservice.repository.TicketRepository;
import org.springframework.stereotype.Service;
<<<<<<< HEAD
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
=======

import java.time.LocalDateTime;
>>>>>>> origin/master
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

<<<<<<< HEAD
    private static final Logger logger = LoggerFactory.getLogger(TicketService.class);
=======
>>>>>>> origin/master
    private final TicketRepository ticketRepository;
    private final RoutesServiceClient routesServiceClient;

    public TicketService(TicketRepository ticketRepository, RoutesServiceClient routesServiceClient) {
        this.ticketRepository = ticketRepository;
        this.routesServiceClient = routesServiceClient;
    }

    public TicketResponse createTicket(CreateTicketRequest request) {
<<<<<<< HEAD
        logger.info("Creating ticket for userId={} and tripId={}", request.userId(), request.tripId());
=======
>>>>>>> origin/master
        routesServiceClient.tripExists(request.tripId());

        Ticket ticket = new Ticket();
        ticket.setUserId(request.userId());
<<<<<<< HEAD
        UUID tripId = UUID.nameUUIDFromBytes(String.valueOf(request.tripId()).getBytes(StandardCharsets.UTF_8));
        logger.debug("Mapped tripId {} to persisted UUID {}", request.tripId(), tripId);
        ticket.setTripId(tripId);
=======
        ticket.setTripId(request.tripId());
>>>>>>> origin/master
        ticket.setStatus(TicketStatus.BOOKED);
        ticket.setCreatedAt(LocalDateTime.now());

        return toResponse(ticketRepository.save(ticket));
    }

    public TicketResponse getTicketById(UUID ticketId) {
        return toResponse(findTicketOrThrow(ticketId));
    }

    public List<TicketResponse> getTicketsByUserId(UUID userId) {
        return ticketRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TicketResponse updateTicket(UUID ticketId, UpdateTicketRequest request) {
        Ticket ticket = findTicketOrThrow(ticketId);
        ticket.setStatus(request.status());
        return toResponse(ticketRepository.save(ticket));
    }

    public TicketResponse cancelTicket(UUID ticketId) {
        Ticket ticket = findTicketOrThrow(ticketId);
        ticket.setStatus(TicketStatus.CANCELLED);
        return toResponse(ticketRepository.save(ticket));
    }

    private Ticket findTicketOrThrow(UUID ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + ticketId));
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getUserId(),
                ticket.getTripId(),
                ticket.getPaymentId(),
                ticket.getStatus(),
                ticket.getCreatedAt()
        );
    }
}