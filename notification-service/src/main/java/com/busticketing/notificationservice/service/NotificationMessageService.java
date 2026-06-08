package com.busticketing.notificationservice.service;

import com.busticketing.notificationservice.model.EventType;
import org.springframework.stereotype.Service;

@Service
public class NotificationMessageService {

    public String createTitle(EventType eventType) {
        return switch (eventType) {
            case PAYMENT_COMPLETED -> "Payment Successful";
            case PAYMENT_FAILED -> "Payment Failed";
            case TICKET_BOOKED -> "Booking Confirmed";
            case TICKET_PAID -> "Ticket Purchase Confirmed";
            case TICKET_CANCELLED -> "Ticket Cancelled";
            case USER_CREATED -> "Welcome to Bus Ticketing";
            case USER_UPDATED -> "Profile Updated";
            case PASSWORD_UPDATED -> "Password Updated";
        };
    }

    public String createMessage(EventType eventType) {
        return switch (eventType) {
            case PAYMENT_COMPLETED -> "Your payment has been completed successfully.";
            case PAYMENT_FAILED -> "Your payment failed. Please try again.";
            case TICKET_BOOKED -> "Your ticket has been successfully booked.";
            case TICKET_PAID -> "Your ticket has been paid and confirmed.";
            case TICKET_CANCELLED -> "Your ticket has been cancelled.";
            case USER_CREATED -> "Your account has been created successfully.";
            case USER_UPDATED -> "Your profile information has been updated.";
            case PASSWORD_UPDATED -> "Your password has been updated successfully.";
        };
    }
}