package com.busticketing.notificationservice.controller;

import com.busticketing.notificationservice.dto.NotificationResponse;
import com.busticketing.notificationservice.exception.NotificationNotFoundException;
import com.busticketing.notificationservice.model.Notification;
import com.busticketing.notificationservice.repository.NotificationRepository;
import com.busticketing.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/{id}")
    public NotificationResponse getNotificationById(@PathVariable UUID id) {
        return notificationService.getNotificationById(id);
    }

    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getNotificationsByUserId(
            @PathVariable UUID userId
    ) {
        return notificationService.getNotificationsByUserId(userId);
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markAsRead(
            @PathVariable UUID id
    ) {
        return notificationService.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @PathVariable UUID id
    ) {
        notificationService.deleteNotification(id);
    }
}
