package com.example.ticketmanagementservice.publisher;

import com.example.ticketmanagementservice.config.RabbitMQConfig;
import com.example.ticketmanagementservice.dto.NotificationEvent;
import com.example.ticketmanagementservice.model.EventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishTicketBooked(UUID ticketId, UUID userId) {
        publish(ticketId, userId, EventType.TICKET_BOOKED, "ticket.booked");
    }

    public void publishTicketCancelled(UUID ticketId, UUID userId) {
        publish(ticketId, userId, EventType.TICKET_CANCELLED, "ticket.cancelled");
    }

    public void publishTicketPaid(UUID ticketId, UUID userId) {
        publish(ticketId, userId, EventType.TICKET_PAID, "ticket.paid");
    }

    private void publish(UUID ticketId, UUID userId, EventType eventType, String routingKey) {
        NotificationEvent event = NotificationEvent.builder()
                .ticketId(ticketId)
                .userId(userId)
                .eventType(eventType)
                .build();

        log.info("[AMQP] Publishing message: exchange={}, routingKey={}, eventType={}, ticketId={}, userId={}",
                RabbitMQConfig.NOTIFICATION_EXCHANGE, routingKey, eventType, ticketId, userId);

        rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICATION_EXCHANGE, routingKey, event);
    }
}
