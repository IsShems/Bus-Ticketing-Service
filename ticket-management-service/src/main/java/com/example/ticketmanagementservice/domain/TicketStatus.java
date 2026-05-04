package com.example.ticketmanagementservice.domain;

public enum TicketStatus {
    BOOKED("Ticket reserved but not paid"),
    PAID("Payment confirmed"),
    CANCELLED("Ticket cancelled by user"),
    USED("Ticket validated during travel");

    private final String description;

    TicketStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}