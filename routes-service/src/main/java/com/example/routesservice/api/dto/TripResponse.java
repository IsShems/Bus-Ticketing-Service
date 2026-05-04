package com.example.routesservice.api.dto;

import com.example.routesservice.domain.TripStatus;

import java.time.LocalDateTime;

public record TripResponse(
        Long id,
        Long routeId,
        String fromStation,
        String toStation,
        LocalDateTime departureTime,
        String busNumber,
        String driver,
        TripStatus status
) {
}
