package com.example.routesservice.service;

import com.example.routesservice.api.dto.CreateRouteRequest;
import com.example.routesservice.api.dto.CreateTripRequest;
import com.example.routesservice.api.dto.RouteResponse;
import com.example.routesservice.api.dto.StopResponse;
import com.example.routesservice.api.dto.TripResponse;
import com.example.routesservice.api.dto.UpdateTripRequest;
import com.example.routesservice.domain.Route;
import com.example.routesservice.domain.ScheduledTrip;
import com.example.routesservice.domain.Stop;
import com.example.routesservice.repository.RouteRepository;
import com.example.routesservice.repository.ScheduledTripRepository;
import com.example.routesservice.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;
    private final ScheduledTripRepository tripRepository;

    public List<RouteResponse> getRoutes() {
        return routeRepository.findAll().stream()
                .map(this::toRouteResponse)
                .toList();
    }

    public List<StopResponse> getStopsForRoute(Long routeId) {
        ensureRouteExists(routeId);
        return stopRepository.findByRouteIdOrderByStopOrderAsc(routeId).stream()
                .map(this::toStopResponse)
                .toList();
    }

    public RouteResponse createRoute(CreateRouteRequest request) {
        Route route = new Route();
        route.setActive(request.active());

        request.stops().stream()
                .sorted(Comparator.comparingInt(CreateRouteRequest.StopInput::stopOrder))
                .forEach(stopInput -> {
                    Stop stop = new Stop();
                    stop.setStation(stopInput.station());
                    stop.setStopOrder(stopInput.stopOrder());
                    stop.setArrivalOffset(Duration.ofMinutes(stopInput.arrivalOffsetMinutes()));
                    route.addStop(stop);
                });

        return toRouteResponse(routeRepository.save(route));
    }

    public List<TripResponse> getTrips(String fromStation, String toStation, LocalDateTime fromDeparture, LocalDateTime toDeparture) {
        return tripRepository.findAll().stream()
                .filter(t -> fromDeparture == null || !t.getDepartureTime().isBefore(fromDeparture))
                .filter(t -> toDeparture == null || !t.getDepartureTime().isAfter(toDeparture))
                .filter(t -> fromStation == null || matchesFirstStop(t.getRoute(), fromStation))
                .filter(t -> toStation == null || matchesLastStop(t.getRoute(), toStation))
                .map(this::toTripResponse)
                .toList();
    }

    public TripResponse getTrip(Long tripId) {
        ScheduledTrip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found: " + tripId));
        return toTripResponse(trip);
    }

    private boolean matchesFirstStop(Route route, String station) {
        return route.getStops().stream()
                .min(Comparator.comparingInt(Stop::getStopOrder))
                .map(s -> s.getStation().equalsIgnoreCase(station))
                .orElse(false);
    }

    private boolean matchesLastStop(Route route, String station) {
        return route.getStops().stream()
                .max(Comparator.comparingInt(Stop::getStopOrder))
                .map(s -> s.getStation().equalsIgnoreCase(station))
                .orElse(false);
    }

    public TripResponse createTrip(CreateTripRequest request) {
        Route route = routeRepository.findById(request.routeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Route not found: " + request.routeId()));
        if (!route.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot create trip for inactive route: " + route.getId());
        }

        ScheduledTrip trip = new ScheduledTrip();
        trip.setRoute(route);
        trip.setDepartureTime(request.departureTime());
        trip.setBusNumber(request.busNumber());
        trip.setDriver(request.driver());
        return toTripResponse(tripRepository.save(trip));
    }

    public TripResponse updateTrip(Long tripId, UpdateTripRequest request) {
        ScheduledTrip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found: " + tripId));

        if (request.departureTime() != null) {
            trip.setDepartureTime(request.departureTime());
        }
        if (request.busNumber() != null && !request.busNumber().isBlank()) {
            trip.setBusNumber(request.busNumber());
        }
        if (request.driver() != null && !request.driver().isBlank()) {
            trip.setDriver(request.driver());
        }
        if (request.status() != null) {
            trip.setStatus(request.status());
        }

        return toTripResponse(trip);
    }

    public List<String> getLocations() {
        return stopRepository.findDistinctStations();
    }

    public void deactivateRoute(Long routeId) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Route not found: " + routeId));
        route.setActive(false);
    }

    private void ensureRouteExists(Long routeId) {
        if (!routeRepository.existsById(routeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Route not found: " + routeId);
        }
    }

    private RouteResponse toRouteResponse(Route route) {
        List<Stop> orderedStops = route.getStops().stream()
                .sorted(Comparator.comparingInt(Stop::getStopOrder))
                .toList();
        String departure = orderedStops.isEmpty() ? null : orderedStops.getFirst().getStation();
        String arrival = orderedStops.isEmpty() ? null : orderedStops.getLast().getStation();
        return new RouteResponse(route.getId(), route.isActive(), departure, arrival, orderedStops.size());
    }

    private StopResponse toStopResponse(Stop stop) {
        return new StopResponse(stop.getId(), stop.getStation(), stop.getStopOrder(), stop.getArrivalOffset().toMinutes());
    }

    private TripResponse toTripResponse(ScheduledTrip trip) {
        List<Stop> orderedStops = trip.getRoute().getStops().stream()
                .sorted(Comparator.comparingInt(Stop::getStopOrder))
                .toList();
        return new TripResponse(
                trip.getId(),
                trip.getRoute().getId(),
                orderedStops.isEmpty() ? null : orderedStops.getFirst().getStation(),
                orderedStops.isEmpty() ? null : orderedStops.getLast().getStation(),
                trip.getDepartureTime(),
                trip.getBusNumber(),
                trip.getDriver(),
                trip.getStatus()
        );
    }

}
