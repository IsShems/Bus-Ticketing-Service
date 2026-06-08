package com.busticketing.notificationservice.service;

import com.busticketing.notificationservice.model.EventType;
import com.busticketing.notificationservice.model.NotificationType;
import org.springframework.stereotype.Service;

@Service
public class NotificationTypeMapper {

    public NotificationType map(EventType eventType) {
        return switch (eventType) {
            case PAYMENT_COMPLETED, TICKET_BOOKED, TICKET_PAID, USER_CREATED -> NotificationType.CONFIRMATION;

            case PAYMENT_FAILED, TICKET_CANCELLED -> NotificationType.ALERT;

            case USER_UPDATED, PASSWORD_UPDATED -> NotificationType.UPDATE;
        };
    }
}