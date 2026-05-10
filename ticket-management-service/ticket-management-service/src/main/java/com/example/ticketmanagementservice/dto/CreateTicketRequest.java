package com.example.ticketmanagementservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateTicketRequest(
        @NotNull UUID userId,
        @NotNull UUID tripId
) {
}