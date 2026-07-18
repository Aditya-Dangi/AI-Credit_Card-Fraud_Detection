package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.dto.response.DashboardResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.dto.response.UserResponse;
import com.bank.frauddetection.entity.CardStatus;
import com.bank.frauddetection.repository.CardRepository;
import com.bank.frauddetection.repository.FraudAlertRepository;
import com.bank.frauddetection.repository.TransactionRepository;
import com.bank.frauddetection.repository.UserRepository;
import com.bank.frauddetection.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl
        implements AdminDashboardService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    private final FraudAlertRepository fraudAlertRepository;

    @Override
    public DashboardResponse getDashboard() {

        return DashboardResponse.builder()
                .totalUsers(
                        userRepository.count())

                .totalCards(
                        cardRepository.count())

                .totalTransactions(
                        transactionRepository.count())

                .totalFraudAlerts(
                        fraudAlertRepository.count())

                .pendingFraudAlerts(
                        fraudAlertRepository
                                .countByReviewStatus(
                                        "PENDING"))

                .blockedCards(
                        cardRepository
                                .countByStatus(
                                        CardStatus.BLOCKED))

                .build();
    }
    @Override
    public List<UserResponse> getUsers() {

        return userRepository.findAll()

                .stream()

                .map(user -> UserResponse.builder()

                        .id(user.getId())

                        .username(user.getUsername())

                        .email(user.getEmail())

                        .role(user.getRole())

                        .createdAt(user.getCreatedAt())

                        .build())

                .toList();

    }

    @Override
    public List<CardResponse> getCards() {

        return cardRepository.findAll()

                .stream()

                .map(card -> CardResponse.builder()

                        .id(card.getId())

                        .cardNumber(card.getCardNumber())

                        .holderName(card.getHolderName())

                        .status(card.getStatus())

                        .creditLimit(card.getCreditLimit())

                        .currentBalance(card.getCurrentBalance())

                        .availableCredit(card.getAvailableCredit())

                        .expiryDate(card.getExpiryDate())

                        .build())

                .toList();

    }

    @Override
    public List<TransactionResponse> getTransactions() {

        return transactionRepository.findAll()

                .stream()

                .map(transaction -> TransactionResponse.builder()

                        .id(transaction.getId())

                        .cardId(transaction.getCard().getId())

                        .merchantName(transaction.getMerchantName())

                        .amount(transaction.getAmount())

                        .country(transaction.getCountry())

                        .status(transaction.getStatus())

                        .transactionTime(transaction.getTransactionTime())

                        .fraudReason(transaction.getFraudReason())

                        .build())

                .toList();

    }
}