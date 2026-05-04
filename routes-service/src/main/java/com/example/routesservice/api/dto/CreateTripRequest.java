package com.example.routesservice.api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateTripRequest(
        @NotNull Long routeId,
        @NotNull @Future LocalDateTime departureTime,
        @NotEmpty String busNumber,
        @NotEmpty String driver
) {
}
