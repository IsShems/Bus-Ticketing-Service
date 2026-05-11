package com.example.ticketmanagementservice.dto;

import com.example.ticketmanagementservice.domain.TicketStatus;
<<<<<<< HEAD
import io.swagger.v3.oas.annotations.media.Schema;
=======
>>>>>>> origin/master

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketResponse(
<<<<<<< HEAD
        @Schema(example = "33333333-3333-3333-3333-333333333333")
        UUID id,
        @Schema(example = "11111111-1111-1111-1111-111111111111")
        UUID userId,
        @Schema(example = "22222222-2222-2222-2222-222222222222")
=======
        UUID id,
        UUID userId,
>>>>>>> origin/master
        UUID tripId,
        UUID paymentId,
        TicketStatus status,
        LocalDateTime createdAt
) {
}