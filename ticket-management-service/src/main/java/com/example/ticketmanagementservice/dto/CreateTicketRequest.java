package com.example.ticketmanagementservice.dto;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record CreateTicketRequest(
        @Schema(example = "11111111-1111-1111-1111-111111111111")
        @NotNull UUID userId,
        @Schema(example = "222")
        @NotNull Long tripId
) {
}