package com.example.ticketmanagementservice.controller;

import com.example.ticketmanagementservice.dto.CreateTicketRequest;
import com.example.ticketmanagementservice.dto.TicketResponse;
import com.example.ticketmanagementservice.dto.UpdateTicketRequest;
import com.example.ticketmanagementservice.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/tickets")
@Tag(name = "Ticket Management")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @Operation(summary = "Create ticket")
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.createTicket(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by id")
    public TicketResponse getTicket(@PathVariable("id") UUID ticketId) {
        return ticketService.getTicketById(ticketId);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get tickets for user")
    public List<TicketResponse> getTicketsForUser(@PathVariable UUID userId) {
        return ticketService.getTicketsByUserId(userId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update ticket status")
    public TicketResponse updateTicket(@PathVariable("id") UUID ticketId, @Valid @RequestBody UpdateTicketRequest request) {
        return ticketService.updateTicket(ticketId, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel ticket")
    public TicketResponse cancelTicket(@PathVariable("id") UUID ticketId) {
        return ticketService.cancelTicket(ticketId);
    }
}