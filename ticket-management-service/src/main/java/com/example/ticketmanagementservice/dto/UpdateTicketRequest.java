package com.example.ticketmanagementservice.dto;

import com.example.ticketmanagementservice.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketRequest(
        @NotNull TicketStatus status
) {
}