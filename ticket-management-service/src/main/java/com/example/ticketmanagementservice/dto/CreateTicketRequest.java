package com.example.ticketmanagementservice.dto;

import jakarta.validation.constraints.NotNull;
<<<<<<< HEAD
import io.swagger.v3.oas.annotations.media.Schema;
=======
>>>>>>> origin/master

import java.util.UUID;

public record CreateTicketRequest(
<<<<<<< HEAD
        @Schema(example = "11111111-1111-1111-1111-111111111111")
        @NotNull UUID userId,
        @Schema(example = "222")
        @NotNull Long tripId
=======
        @NotNull UUID userId,
        @NotNull UUID tripId
>>>>>>> origin/master
) {
}