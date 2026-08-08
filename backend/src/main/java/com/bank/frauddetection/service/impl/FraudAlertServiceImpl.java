package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.response.FraudAlertResponse;
import com.bank.frauddetection.entity.*;
import com.bank.frauddetection.exception.AccessDeniedException;
import com.bank.frauddetection.exception.CardNotFoundException;
import com.bank.frauddetection.exception.FraudAlertNotFoundException;
import com.bank.frauddetection.exception.UserNotFoundException;
import com.bank.frauddetection.repository.CardRepository;
import com.bank.frauddetection.repository.FraudAlertRepository;
import com.bank.frauddetection.repository.TransactionRepository;
import com.bank.frauddetection.repository.UserRepository;
import com.bank.frauddetection.service.EmailService;
import com.bank.frauddetection.service.FraudAlertService;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FraudAlertServiceImpl implements FraudAlertService {

    private final FraudAlertRepository fraudAlertRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    @Override
    public List<FraudAlertResponse> getAllAlerts() {
        User currentUser =
                userService.getCurrentUser();
        if(!currentUser.getRole().isAdministrator()){
            throw new AccessDeniedException(
                    "Only admins can review fraud alerts");
        }
        return fraudAlertRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<FraudAlertResponse> getPendingAlerts() {

        User currentUser =
                userService.getCurrentUser();

        if(!currentUser.getRole().isAdministrator()){
            throw new AccessDeniedException(
                    "Only admins can review fraud alerts");
        }

        return fraudAlertRepository
                .findByReviewStatus("PENDING")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<FraudAlertResponse> getMyPendingAlerts() {

        User currentUser = userService.getCurrentUser();

        return fraudAlertRepository
                .findByUserIdAndReviewStatus(currentUser.getId(), "PENDING")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public FraudAlertResponse markAsReviewed(Long alertId) {

        FraudAlert alert =
                fraudAlertRepository.findById(alertId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "Alert not found"));

        alert.setReviewStatus("REVIEWED");

        return mapToResponse(fraudAlertRepository.save(alert));
    }

    @Override
    public FraudAlertResponse approveAlert(
            Long alertId) {

        User currentUser =
                userService.getCurrentUser();

        if (!currentUser.getRole().isAdministrator()) {
            throw new AccessDeniedException(
                    "Only admins can review fraud alerts");
        }

        FraudAlert alert =
                fraudAlertRepository.findById(alertId)
                        .orElseThrow(() ->
                                new FraudAlertNotFoundException(
                                        "Alert not found"));

        alert.setReviewStatus("APPROVED");

        FraudAlert updatedAlert =
                fraudAlertRepository.save(alert);

        User user =
                userRepository.findById(
                                updatedAlert.getUserId())
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "User not found"));
        notificationService.createNotification(
                user,
                "Fraud Alert Approved",
                "Your transaction has been approved after review.",
                NotificationType.FRAUD_APPROVED
        );
        emailService.sendFraudApprovedEmail(
                user,
                updatedAlert);

        return mapToResponse(updatedAlert);
    }

    @Override
    public FraudAlertResponse rejectAlert(
            Long alertId) {

        User currentUser =
                userService.getCurrentUser();

        if (!currentUser.getRole().isAdministrator()) {
            throw new AccessDeniedException(
                    "Only admins can review fraud alerts");
        }

        FraudAlert alert =
                fraudAlertRepository.findById(alertId)
                        .orElseThrow(() ->
                                new FraudAlertNotFoundException(
                                        "Alert not found"));

        alert.setReviewStatus("REJECTED");

        Card card =
                cardRepository.findById(
                                alert.getCardId())
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));

        card.setStatus(CardStatus.BLOCKED);

        cardRepository.save(card);

        FraudAlert updatedAlert =
                fraudAlertRepository.save(alert);

        User user =
                userRepository.findById(
                                updatedAlert.getUserId())
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "User not found"));
        notificationService.createNotification(
                user,
                "Card Blocked",
                "Your card has been blocked due to confirmed fraud.",
                NotificationType.FRAUD_REJECTED
        );
        emailService.sendFraudRejectedEmail(
                user,
                updatedAlert);

        return mapToResponse(updatedAlert);
    }

    private FraudAlertResponse mapToResponse(
            FraudAlert alert) {

        return FraudAlertResponse.builder()
                .id(alert.getId())
                .userId(alert.getUserId())
                .cardId(alert.getCardId())
                .transactionId(alert.getTransactionId())
                .fraudReason(alert.getFraudReason())
                .riskScore(alert.getRiskScore())
                .reviewStatus(alert.getReviewStatus())
                .createdAt(alert.getCreatedAt())

                .aiRiskLevel(alert.getAiRiskLevel())
                .aiExplanation(alert.getAiExplanation())
                .aiRecommendation(alert.getAiRecommendation())
                .aiConfidence(alert.getAiConfidence())
                .aiModel(alert.getAiModel())

                .build();
    }
}