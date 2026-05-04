package com.example.ticketmanagementservice.dto;

import com.example.ticketmanagementservice.domain.TicketStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        UUID userId,
        UUID tripId,
        UUID paymentId,
        TicketStatus status,
        LocalDateTime createdAt
) {
}