package com.example.apigateway.controller;

import com.example.apigateway.service.ProxyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "API Gateway", description = "Central proxy gateway for bus ticketing microservices")
public class ProxyController {

    private final ProxyService proxyService;

    public ProxyController(ProxyService proxyService) {
        this.proxyService = proxyService;
    }

    @GetMapping({"", "/"})
    @Operation(summary = "Gateway info", description = "Returns gateway status and available routes")
    public Map<String, Object> gatewayInfo() {
        return Map.of(
                "service", "api-gateway",
                "status", "up",
                "version", "1.0.0-checkpoint2",
                "routes", new String[]{
                        "GET    /api/trips",
                        "POST   /api/trips",
                        "GET    /api/routes",
                        "POST   /api/routes",
                        "GET    /api/routes/{routeId}",
                        "GET    /api/routes/{routeId}/stops",
                        "GET    /api/locations",
                        "GET    /api/users/{userId}",
                        "POST   /api/users",
                        "POST   /api/auth/login",
                        "GET    /api/notifications/user/{userId}",
                        "GET    /api/notifications/{notificationId}",
                        "PATCH  /api/notifications/{notificationId}/read",
                        "DELETE /api/notifications/{notificationId}",
                        "GET    /api/tickets",
                        "POST   /api/tickets",
                        "GET    /api/tickets/{ticketId}",
                        "GET    /api/tickets/user/{userId}"
                }
        );
    }

    @GetMapping("/locations")
    @Operation(summary = "Get locations")
    public ResponseEntity<byte[]> getLocations(HttpServletRequest request) {
        return proxyService.forward(request, null);
    }

    @GetMapping("/routes")
    @Operation(summary = "Get routes")
    public ResponseEntity<byte[]> getRoutes(HttpServletRequest request) {
        return proxyService.forward(request, null);
    }

    @PostMapping("/routes")
    @Operation(summary = "Create route")
    public ResponseEntity<byte[]> createRoute(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxyService.forward(request, body);
    }

    @GetMapping("/routes/{routeId}")
    @Operation(summary = "Get route by id")
    public ResponseEntity<byte[]> getRouteById(HttpServletRequest request, @PathVariable Long routeId) {
        return proxyService.forward(request, null);
    }

    @GetMapping("/routes/{routeId}/stops")
    @Operation(summary = "Get route stops")
    public ResponseEntity<byte[]> getRouteStops(HttpServletRequest request, @PathVariable Long routeId) {
        return proxyService.forward(request, null);
    }

    @PutMapping("/routes/{routeId}")
    @Operation(summary = "Update route")
    public ResponseEntity<byte[]> updateRoute(HttpServletRequest request, @RequestBody(required = false) byte[] body, @PathVariable Long routeId) {
        return proxyService.forward(request, body);
    }

    @DeleteMapping("/routes/{routeId}")
    @Operation(summary = "Delete route")
    public ResponseEntity<byte[]> deleteRoute(HttpServletRequest request, @PathVariable Long routeId) {
        return proxyService.forward(request, null);
    }

    @GetMapping("/trips")
    @Operation(summary = "Get trips")
    public ResponseEntity<byte[]> getTrips(HttpServletRequest request) {
        return proxyService.forward(request, null);
    }

    @PostMapping("/trips")
    @Operation(summary = "Create trip")
    public ResponseEntity<byte[]> createTrip(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxyService.forward(request, body);
    }

    @GetMapping("/trips/{tripId}")
    @Operation(summary = "Get trip by id")
    public ResponseEntity<byte[]> getTripById(HttpServletRequest request, @PathVariable Long tripId) {
        return proxyService.forward(request, null);
    }

    @PutMapping("/trips/{tripId}")
    @Operation(summary = "Update trip")
    public ResponseEntity<byte[]> updateTrip(HttpServletRequest request, @RequestBody(required = false) byte[] body, @PathVariable Long tripId) {
        return proxyService.forward(request, body);
    }

    @DeleteMapping("/trips/{tripId}")
    @Operation(summary = "Delete trip")
    public ResponseEntity<byte[]> deleteTrip(HttpServletRequest request, @PathVariable Long tripId) {
        return proxyService.forward(request, null);
    }

    @GetMapping("/users")
    @Operation(summary = "Get users")
    public ResponseEntity<byte[]> getUsers(HttpServletRequest request) {
        return proxyService.forward(request, null);
    }

    @PostMapping("/users")
    @Operation(summary = "Create user")
    public ResponseEntity<byte[]> createUser(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxyService.forward(request, body);
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Get user by id")
    public ResponseEntity<byte[]> getUserById(HttpServletRequest request, @PathVariable String userId) {
        return proxyService.forward(request, null);
    }

    @PutMapping("/users/{userId}")
    @Operation(summary = "Update user")
    public ResponseEntity<byte[]> updateUser(HttpServletRequest request, @RequestBody(required = false) byte[] body, @PathVariable String userId) {
        return proxyService.forward(request, body);
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Delete user")
    public ResponseEntity<byte[]> deleteUser(HttpServletRequest request, @PathVariable String userId) {
        return proxyService.forward(request, null);
    }

    @PutMapping("/users/{userId}/password")
    @Operation(summary = "Change user password")
    public ResponseEntity<byte[]> changeUserPassword(
            HttpServletRequest request,
            @RequestBody(required = false) byte[] body,
            @PathVariable String userId
    ) {
        return proxyService.forward(request, body);
    }

    @GetMapping("/notifications/user/{userId}")
    @Operation(summary = "Get notifications by user")
    public ResponseEntity<byte[]> getNotificationsByUser(HttpServletRequest request, @PathVariable String userId) {
        return proxyService.forward(request, null);
    }

    @GetMapping("/notifications/{notificationId}")
    @Operation(summary = "Get notification by id")
    public ResponseEntity<byte[]> getNotificationById(HttpServletRequest request, @PathVariable String notificationId) {
        return proxyService.forward(request, null);
    }

    @PatchMapping("/notifications/{notificationId}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<byte[]> markNotificationAsRead(HttpServletRequest request, @RequestBody(required = false) byte[] body, @PathVariable String notificationId) {
        return proxyService.forward(request, body);
    }

    @DeleteMapping("/notifications/{notificationId}")
    @Operation(summary = "Delete notification")
    public ResponseEntity<byte[]> deleteNotification(HttpServletRequest request, @PathVariable String notificationId) {
        return proxyService.forward(request, null);
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Authenticate user", description = "User login")
    public ResponseEntity<byte[]> authenticate(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxyService.forward(request, body);
    }

    @GetMapping("/tickets")
    @Operation(summary = "Get tickets")
    public ResponseEntity<byte[]> getTickets(HttpServletRequest request) {
        return proxyService.forward(request, null);
    }

    @PostMapping("/tickets")
    @Operation(summary = "Create ticket")
    public ResponseEntity<byte[]> createTicket(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxyService.forward(request, body);
    }

    @GetMapping("/tickets/{ticketId}")
    @Operation(summary = "Get ticket by id")
    public ResponseEntity<byte[]> getTicketById(HttpServletRequest request, @PathVariable Long ticketId) {
        return proxyService.forward(request, null);
    }

    @GetMapping("/tickets/user/{userId}")
    @Operation(summary = "Get tickets by user")
    public ResponseEntity<byte[]> getUserTickets(HttpServletRequest request, @PathVariable String userId) {
        return proxyService.forward(request, null);
    }

    @DeleteMapping("/tickets/{ticketId}")
    @Operation(summary = "Delete ticket")
    public ResponseEntity<byte[]> deleteTicket(HttpServletRequest request, @PathVariable Long ticketId) {
        return proxyService.forward(request, null);
    }

    @PatchMapping("/tickets/{ticketId}")
    @Operation(summary = "Patch ticket")
    public ResponseEntity<byte[]> patchTicket(HttpServletRequest request, @RequestBody(required = false) byte[] body, @PathVariable Long ticketId) {
        return proxyService.forward(request, body);
    }
}
