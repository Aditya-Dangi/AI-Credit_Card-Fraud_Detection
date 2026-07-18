package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.response.NotificationResponse;
import com.bank.frauddetection.entity.NotificationType;
import com.bank.frauddetection.entity.User;

import java.util.List;

public interface NotificationService {

    void createNotification(
            User user,
            String title,
            String message,
            NotificationType type
    );
    List<NotificationResponse>
    getMyNotifications();
    List<NotificationResponse>
    getUnreadNotifications();
    NotificationResponse
    markAsRead(Long notificationId);
    long getUnreadCount();
    void deleteNotification(Long notificationId);
}