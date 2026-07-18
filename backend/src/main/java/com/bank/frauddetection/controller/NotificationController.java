package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.response.NotificationResponse;
import com.bank.frauddetection.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse>
    getMyNotifications() {
        return notificationService.getMyNotifications();
    }

    @GetMapping("/unread")
    public List<NotificationResponse>
    getUnreadNotifications() {
        return notificationService.getUnreadNotifications();
    }

    @GetMapping("/count")
    public long
    getUnreadCount() {
        return notificationService.getUnreadCount();
    }

    @PutMapping("/{id}/read")
    public NotificationResponse
    markAsRead(@PathVariable Long id) {
        return notificationService.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    public void
    deleteNotification(
            @PathVariable Long id) {
        notificationService.deleteNotification(id);
    }
}