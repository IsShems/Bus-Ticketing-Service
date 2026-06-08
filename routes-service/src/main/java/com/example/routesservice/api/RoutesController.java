package com.example.routesservice.api;

import com.example.routesservice.api.dto.CreateRouteRequest;
import com.example.routesservice.api.dto.CreateTripRequest;
import com.example.routesservice.api.dto.RouteResponse;
import com.example.routesservice.api.dto.StopResponse;
import com.example.routesservice.api.dto.TripResponse;
import com.example.routesservice.api.dto.UpdateTripRequest;
import com.example.routesservice.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@Tag(name = "Routes", description = "Route and trip management endpoints")
@RequiredArgsConstructor
public class RoutesController {

    private final RouteService routeService;

    @GetMapping("/")
    @Operation(summary = "Health check", description = "Simple service liveness endpoint")
    public String home() {
        return "Routes service is up";
    }

    @GetMapping("/routes")
    @Operation(summary = "Get all routes", description = "Returns all routes with departure and arrival stations")
    public List<RouteResponse> getRoutes() {
        return routeService.getRoutes();
    }

    @PostMapping("/routes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create route", description = "Creates a route with ordered stops")
    public RouteResponse createRoute(@Valid @RequestBody CreateRouteRequest request) {
        return routeService.createRoute(request);
    }

    @GetMapping("/routes/{id}/stops")
    @Operation(summary = "Get route stops", description = "Returns ordered stops for a specific route")
    public List<StopResponse> getRouteStops(@PathVariable("id") Long routeId) {
        return routeService.getStopsForRoute(routeId);
    }

    @GetMapping("/trips")
    @Operation(summary = "Get trips", description = "Search trips by optional stations and departure time range")
    public List<TripResponse> getTrips(
            @Parameter(description = "Departure station name") 
            @RequestParam(value = "fromStation", required = false) String fromStation,
            @Parameter(description = "Arrival station name")
            @RequestParam(value = "toStation", required = false) String toStation,
            @Parameter(description = "Earliest departure time (ISO-8601)")
            @RequestParam(value = "fromDeparture", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDeparture,
            @Parameter(description = "Latest departure time (ISO-8601)")
            @RequestParam(value = "toDeparture", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDeparture) {
        return routeService.getTrips(fromStation, toStation, fromDeparture, toDeparture);
    }

    @PostMapping("/trips")
        @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create scheduled trip", description = "Creates a new scheduled trip instance for a route")
    public TripResponse createTrip(@Valid @RequestBody CreateTripRequest request) {
        return routeService.createTrip(request);
    }

    @GetMapping("/trips/{id}")
    @Operation(summary = "Get trip by id", description = "Retrieves a specific trip by ID")
    public TripResponse getTrip(@PathVariable("id") Long tripId) {
        return routeService.getTrip(tripId);
    }

    @PutMapping("/trips/{id}")
    @Operation(summary = "Update trip", description = "Updates trip timing, bus, driver or status")
    public TripResponse updateTrip(@PathVariable("id") Long tripId, @RequestBody UpdateTripRequest request) {
        return routeService.updateTrip(tripId, request);
    }

    @GetMapping("/locations")
    @Operation(summary = "List locations", description = "Lists unique station names in the network")
    public List<String> getLocations() {
        return routeService.getLocations();
    }

    @DeleteMapping("/routes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate route", description = "Marks route as inactive")
    public void deactivateRoute(@PathVariable("id") Long routeId) {
        routeService.deactivateRoute(routeId);
    }
}
