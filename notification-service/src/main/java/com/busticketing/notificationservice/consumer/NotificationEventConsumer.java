package com.busticketing.notificationservice.consumer;

import com.busticketing.notificationservice.client.UserServiceClient;
import com.busticketing.notificationservice.config.RabbitMQConfig;
import com.busticketing.notificationservice.dto.CreateNotificationRequest;
import com.busticketing.notificationservice.dto.NotificationEvent;
import com.busticketing.notificationservice.dto.UserResponse;
import com.busticketing.notificationservice.model.NotificationType;
import com.busticketing.notificationservice.service.EmailService;
import com.busticketing.notificationservice.service.NotificationMessageService;
import com.busticketing.notificationservice.service.NotificationService;
import com.busticketing.notificationservice.service.NotificationTypeMapper;
import com.busticketing.notificationservice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventConsumer {

    private final NotificationService notificationService;
    private final EmailService emailService;
    private final UserServiceClient userServiceClient;
    private final SmsService smsService;
    private final NotificationMessageService notificationMessageService;
    private final NotificationTypeMapper notificationTypeMapper;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotificationEvent(NotificationEvent event) {

        log.info("[AMQP] Received notification event: {}", event.getEventType());

        UserResponse user = userServiceClient.getUserById(event.getUserId());

        NotificationType notificationType =
                notificationTypeMapper.map(event.getEventType());

        String title =
                notificationMessageService.createTitle(event.getEventType());

        String message =
                notificationMessageService.createMessage(event.getEventType());

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(event.getUserId());
        request.setType(notificationType);
        request.setTitle(title);
        request.setMessage(message);

        notificationService.createNotification(request);

        log.info("Notification created for userId={}", event.getUserId());

        emailService.sendNotificationEmail(user.getEmail(), title, message);
        smsService.sendSms(user.getPhone(), message);

        log.info("Notification delivered to user={}", user.getEmail());
    }
}