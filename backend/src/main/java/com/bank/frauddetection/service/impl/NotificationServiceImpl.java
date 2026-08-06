package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.response.NotificationResponse;
import com.bank.frauddetection.entity.Notification;
import com.bank.frauddetection.entity.NotificationType;
import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.exception.AccessDeniedException;
import com.bank.frauddetection.exception.UserNotFoundException;
import com.bank.frauddetection.repository.NotificationRepository;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserService userService;
    @Override
    public void createNotification(
            User user,
            String title,
            String message,
            NotificationType type) {
        Notification notification =
                Notification.builder()
                        .user(user)
                        .title(title)
                        .message(message)
                        .type(type)
                        .isRead(false)
                        .createdAt(
                                LocalDateTime.now())
                        .build();
        notificationRepository.save(notification);
    }

    @Override
    public void createPaymentReminderNotification(
            User user,
            String title,
            String message,
            String recommendation,
            Integer daysRemaining,
            LocalDate dueDate,
            BigDecimal outstandingBalance) {

        Notification notification =
                Notification.builder()
                        .user(user)
                        .title(title)
                        .message(message)
                        .type(NotificationType.PAYMENT_REMINDER)
                        .recommendation(recommendation)
                        .daysRemaining(daysRemaining)
                        .dueDate(dueDate)
                        .outstandingBalance(outstandingBalance)
                        .isRead(false)
                        .createdAt(LocalDateTime.now())
                        .build();

        notificationRepository.save(notification);
    }

    @Override
    public List<NotificationResponse>
    getMyNotifications() {
        User user = userService.getCurrentUser();

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(
                        user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<NotificationResponse>
    getUnreadNotifications() {
        User user = userService.getCurrentUser();

        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(
                        user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public NotificationResponse
    markAsRead(Long notificationId) {
        User currentUser = userService.getCurrentUser();
        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "Notification not found"));
        if (!notification.getUser()
                .getId()
                .equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "This notification does not belong to you");
        }

        notification.setIsRead(true);

        return mapToResponse(
                notificationRepository.save(
                        notification));
    }

    @Override
    public long getUnreadCount() {

        User user = userService.getCurrentUser();

        return notificationRepository
                .countByUserIdAndIsReadFalse(
                        user.getId());
    }

    @Override
    public void deleteNotification(
            Long notificationId) {
        User currentUser = userService.getCurrentUser();

        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "Notification not found"));

        if (!notification.getUser()
                .getId()
                .equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "This notification does not belong to you");
        }

        notificationRepository.delete(
                notification);
    }

    private NotificationResponse
    mapToResponse(
            Notification notification) {

        return NotificationResponse
                .builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .recommendation(notification.getRecommendation())
                .daysRemaining(notification.getDaysRemaining())
                .dueDate(notification.getDueDate())
                .outstandingBalance(notification.getOutstandingBalance())
                .build();
    }
}
