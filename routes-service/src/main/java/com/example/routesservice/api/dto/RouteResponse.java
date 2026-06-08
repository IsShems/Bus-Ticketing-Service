package com.example.routesservice.api.dto;

public record RouteResponse(
        Long id,
        boolean active,
        String departureCity,
        String arrivalCity,
        long totalDistanceStops
) {
}
