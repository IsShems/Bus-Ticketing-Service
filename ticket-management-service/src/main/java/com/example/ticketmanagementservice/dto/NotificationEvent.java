package com.example.ticketmanagementservice.dto;

import com.example.ticketmanagementservice.model.EventType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@Builder
public class NotificationEvent implements Serializable {
    private UUID userId;
    private UUID ticketId;
    private EventType eventType;
}
