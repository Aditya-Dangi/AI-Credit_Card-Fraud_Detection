package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.ai.dto.AIAnalysisResponse;
import com.bank.frauddetection.ai.service.AIService;
import com.bank.frauddetection.dto.request.CreateTransactionRequest;
import com.bank.frauddetection.dto.response.CardStatementResponse;
import com.bank.frauddetection.dto.response.MonthlySpendingChartResponse;
import com.bank.frauddetection.dto.response.MonthlySpendingResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.entity.*;
import com.bank.frauddetection.exception.AccessDeniedException;
import com.bank.frauddetection.exception.CardBlockedException;
import com.bank.frauddetection.exception.CardNotFoundException;
import com.bank.frauddetection.exception.InsufficientCreditException;
import com.bank.frauddetection.repository.CardRepository;
import com.bank.frauddetection.repository.FraudAlertRepository;
import com.bank.frauddetection.repository.TransactionRepository;
import com.bank.frauddetection.repository.projection.MonthlySpendingProjection;
import com.bank.frauddetection.service.EmailService;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.TransactionService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final UserService userService;
    private final FraudAlertRepository fraudAlertRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final AIService aiService;
    @Override
    public TransactionResponse createTransaction(
            CreateTransactionRequest request) {

        Card card = cardRepository.findById(
                        request.getCardId())
                .orElseThrow(() ->
                        new CardNotFoundException(
                                "Card not found"));

        User currentUser =
                userService.getCurrentUser();

        if (!card.getUser()
                .getId()
                .equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "This card does not belong to you");
        }

        if (card.getStatus() != CardStatus.ACTIVE) {

            throw new CardBlockedException(
                    "Card is blocked");
        }

        if (request.getAmount()
                .compareTo(card.getAvailableCredit()) > 0) {

            throw new InsufficientCreditException(
                    "Insufficient available credit");
        }

        String fraudReason =
                determineFraudReason(
                        request,
                        card);

        TransactionStatus status =
                fraudReason != null
                        ? TransactionStatus.FRAUD_DETECTED
                        : TransactionStatus.SUCCESS;

        card.setCurrentBalance(
                card.getCurrentBalance()
                        .add(request.getAmount()));

        card.setCurrentOutstandingBalance(
                safeAmount(card.getCurrentOutstandingBalance())
                        .add(request.getAmount()));

        card.setAvailableCredit(
                card.getCreditLimit()
                        .subtract(
                                card.getCurrentOutstandingBalance()));

        cardRepository.save(card);

        Transaction transaction =
                Transaction.builder()
                        .card(card)
                        .amount(request.getAmount())
                        .merchantName(
                                request.getMerchantName())
                        .country(
                                request.getCountry())
                        .status(status)
                        .fraudReason(fraudReason)
                        .transactionTime(
                                LocalDateTime.now())
                        .build();

        Transaction saved = transactionRepository.save(transaction);

        if (fraudReason != null) {

            FraudAlert fraudAlert =
                    FraudAlert.builder()
                            .userId(currentUser.getId())
                            .cardId(card.getId())
                            .transactionId(saved.getId())
                            .fraudReason(fraudReason)
                            .riskScore(
                                    calculateRiskScore(
                                            fraudReason))
                            .reviewStatus("PENDING")
                            .createdAt(LocalDateTime.now())
                            .build();

            FraudAlert savedAlert =
                    fraudAlertRepository.save(fraudAlert);

            AIAnalysisResponse ai =
                    aiService.analyzeTransaction(
                            saved,
                            savedAlert);

            savedAlert.setAiRiskLevel(
                    ai.getRiskLevel());

            savedAlert.setAiConfidence(
                    ai.getConfidence());

            savedAlert.setAiRecommendation(
                    ai.getRecommendation());

            savedAlert.setAiExplanation(
                    ai.getExplanation());

            savedAlert.setAiModel(
                    "Gemini-2.5-Flash");

            fraudAlertRepository.save(savedAlert);

            notificationService.createNotification(
                    currentUser,
                    "Fraud Alert",
                    fraudReason,
                    NotificationType.FRAUD_ALERT);

            emailService.sendFraudAlertEmail(
                    currentUser,
                    savedAlert);
        } else {
            notificationService.createNotification(
                    currentUser,
                    "Transaction Successful",
                    "Transaction of ₹"
                            + saved.getAmount()
                            + " completed successfully.",
                    NotificationType.TRANSACTION
            );
            emailService.sendTransactionSuccessEmail(
                    currentUser,
                    saved);
        }

        return mapToResponse(saved);
    }

    @Override
    public List<TransactionResponse>
    getAllTransactions() {

        return transactionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<TransactionResponse>
    getMyTransactions() {

        User user =
                userService.getCurrentUser();

        return transactionRepository
                .findByCardUserId(
                        user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private TransactionResponse mapToResponse(
            Transaction transaction) {

        return TransactionResponse.builder()
                .id(transaction.getId())
                .cardId(
                        transaction.getCard().getId())
                .amount(
                        transaction.getAmount())
                .merchantName(
                        transaction.getMerchantName())
                .country(
                        transaction.getCountry())
                .status(
                        transaction.getStatus())
                .fraudReason(
                        transaction.getFraudReason())
                .transactionTime(
                        transaction.getTransactionTime())
                .build();
    }

    private String determineFraudReason(
            CreateTransactionRequest request,
            Card card) {

        if (request.getAmount()
                .compareTo(
                        new BigDecimal("50000")) >= 0) {

            return "Transaction amount exceeds ₹50,000";
        }

        if (!request.getCountry()
                .equalsIgnoreCase("India")) {

            return "Foreign transaction detected";
        }

        long recentTransactions =
                transactionRepository
                        .countByCardIdAndTransactionTimeAfter(
                                card.getId(),
                                LocalDateTime.now()
                                        .minusMinutes(1));

        if (recentTransactions >= 3) {

            return "Multiple transactions within 1 minute";
        }

        return null;
    }

    private Integer calculateRiskScore(
            String fraudReason) {

        if (fraudReason.contains("50,000")) {
            return 90;
        }

        if (fraudReason.contains("Foreign")) {
            return 75;
        }

        if (fraudReason.contains("1 minute")) {
            return 85;
        }

        return 50;
    }

    private BigDecimal safeAmount(
            BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value;
    }

    @Override
    public List<TransactionResponse>
    getTransactionsByCard(
            Long cardId) {

        Card card =
                cardRepository.findById(cardId)
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));

        User currentUser =
                userService.getCurrentUser();

        if (!card.getUser()
                .getId()
                .equals(currentUser.getId())
                &&
                currentUser.getRole()
                        != Role.ADMIN) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        return transactionRepository
                .findByCardId(cardId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<TransactionResponse>
    getTransactionsByStatus(
            TransactionStatus status) {

        User currentUser =
                userService.getCurrentUser();

        if(currentUser.getRole()
                != Role.ADMIN){

            throw new AccessDeniedException(
                    "Only admins can filter by status");
        }

        return transactionRepository
                .findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<TransactionResponse>
    getTransactionsBetweenDates(
            LocalDateTime start,
            LocalDateTime end) {

        User currentUser =
                userService.getCurrentUser();

        if(currentUser.getRole()
                != Role.ADMIN){

            throw new AccessDeniedException(
                    "Only admins can search date ranges");
        }

        return transactionRepository
                .findByTransactionTimeBetween(
                        start,
                        end)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public MonthlySpendingResponse
    getMonthlySpending(
            Long cardId,
            Integer year,
            Integer month) {

        BigDecimal total =
                transactionRepository
                        .getMonthlySpending(
                                cardId,
                                year,
                                month);

        return MonthlySpendingResponse
                .builder()
                .cardId(cardId)
                .year(year)
                .month(month)
                .totalSpent(total)
                .build();
    }

    @Override
    public CardStatementResponse
    getCardStatement(Long cardId) {

        Card card =
                cardRepository.findById(cardId)
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));

        List<TransactionResponse> transactions =
                transactionRepository
                        .findByCardId(cardId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return CardStatementResponse
                .builder()
                .cardId(cardId)
                .creditLimit(
                        card.getCreditLimit())
                .currentBalance(
                        card.getCurrentBalance())
                .availableCredit(
                        card.getAvailableCredit())
                .transactions(transactions)
                .build();
    }

    @Override
    public List<MonthlySpendingChartResponse>
    getYearlySpending(
            Long cardId,
            Integer year) {

        List<MonthlySpendingProjection> spending =
                transactionRepository.getYearlySpending(
                        cardId,
                        year);

        Map<Integer, BigDecimal> monthlyData =
                spending.stream()
                        .collect(Collectors.toMap(
                                MonthlySpendingProjection::getMonth,
                                MonthlySpendingProjection::getAmount));

        List<MonthlySpendingChartResponse> response =
                new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            response.add(
                    MonthlySpendingChartResponse
                            .builder()
                            .month(month)
                            .monthName(
                                    Month.of(month).name())
                            .amount(
                                    monthlyData.getOrDefault(
                                            month,
                                            BigDecimal.ZERO))
                            .build()
            );
        }
        return response;

    }
}
