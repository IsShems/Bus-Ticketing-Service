package com.example.ticketmanagementservice.service;

import com.example.ticketmanagementservice.client.RoutesServiceClient;
import com.example.ticketmanagementservice.domain.Ticket;
import com.example.ticketmanagementservice.domain.TicketStatus;
import com.example.ticketmanagementservice.dto.CreateTicketRequest;
import com.example.ticketmanagementservice.dto.TicketResponse;
import com.example.ticketmanagementservice.dto.UpdateTicketRequest;
import com.example.ticketmanagementservice.exception.ResourceNotFoundException;
import com.example.ticketmanagementservice.publisher.NotificationEventPublisher;
import com.example.ticketmanagementservice.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

    private static final Logger logger = LoggerFactory.getLogger(TicketService.class);
    private final TicketRepository ticketRepository;
    private final RoutesServiceClient routesServiceClient;
    private final NotificationEventPublisher notificationEventPublisher;

    public TicketService(TicketRepository ticketRepository, RoutesServiceClient routesServiceClient,
                         NotificationEventPublisher notificationEventPublisher) {
        this.ticketRepository = ticketRepository;
        this.routesServiceClient = routesServiceClient;
        this.notificationEventPublisher = notificationEventPublisher;
    }

    public TicketResponse createTicket(CreateTicketRequest request) {
        logger.info("Creating ticket for userId={} and tripId={}", request.userId(), request.tripId());
        routesServiceClient.tripExists(request.tripId());

        Ticket ticket = new Ticket();
        ticket.setUserId(request.userId());
        ticket.setTripId(request.tripId());
        ticket.setStatus(TicketStatus.BOOKED);
        ticket.setCreatedAt(LocalDateTime.now());

        Ticket saved = ticketRepository.save(ticket);
        notificationEventPublisher.publishTicketBooked(saved.getId(), saved.getUserId());
        return toResponse(saved);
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
        Ticket saved = ticketRepository.save(ticket);
        if (request.status() == TicketStatus.PAID) {
            notificationEventPublisher.publishTicketPaid(saved.getId(), saved.getUserId());
        }
        return toResponse(saved);
    }

    public TicketResponse cancelTicket(UUID ticketId) {
        Ticket ticket = findTicketOrThrow(ticketId);
        ticket.setStatus(TicketStatus.CANCELLED);
        Ticket saved = ticketRepository.save(ticket);
        notificationEventPublisher.publishTicketCancelled(saved.getId(), saved.getUserId());
        return toResponse(saved);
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
