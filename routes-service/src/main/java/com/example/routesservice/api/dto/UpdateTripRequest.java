package com.example.routesservice.api.dto;

import com.example.routesservice.domain.TripStatus;

import java.time.LocalDateTime;

public record UpdateTripRequest(
        LocalDateTime departureTime,
        String busNumber,
        String driver,
        TripStatus status
) {
}
