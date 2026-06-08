package com.busticketing.notificationservice.dto;

import com.busticketing.notificationservice.model.EventType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class NotificationEvent {

    private UUID userId;
    private UUID ticketId;
    private EventType eventType;
}