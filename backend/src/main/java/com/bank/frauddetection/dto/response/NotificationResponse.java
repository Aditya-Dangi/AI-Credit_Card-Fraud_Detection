package com.bank.frauddetection.dto.response;

import com.bank.frauddetection.entity.NotificationType;
import lombok.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private String recommendation;
    private Integer daysRemaining;
    private LocalDate dueDate;
    private BigDecimal outstandingBalance;
}
