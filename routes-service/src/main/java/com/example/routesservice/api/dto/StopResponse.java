package com.example.routesservice.api.dto;

public record StopResponse(
        Long id,
        String station,
        int stopOrder,
        long arrivalOffsetMinutes
) {
}
