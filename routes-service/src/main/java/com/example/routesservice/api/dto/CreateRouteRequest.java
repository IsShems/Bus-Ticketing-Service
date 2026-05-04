package com.example.routesservice.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record CreateRouteRequest(
        @NotNull Boolean active,
        @NotEmpty List<@Valid StopInput> stops
) {

    public record StopInput(
            @NotEmpty String station,
            @NotNull @PositiveOrZero Integer stopOrder,
            @NotNull @PositiveOrZero Long arrivalOffsetMinutes
    ) {
    }
}
