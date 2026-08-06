package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.response.CardStatementBillingResponse;
import com.bank.frauddetection.dto.response.NextDueResponse;
import com.bank.frauddetection.dto.response.UpcomingPaymentResponse;
import com.bank.frauddetection.entity.Card;
import com.bank.frauddetection.entity.CardStatement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BillingService {

    void generateMonthlyStatements(LocalDate date);

    void generateDailyReminders(LocalDate date);

    void processOverdueStatements(LocalDate date);

    CardStatement applyPayment(
            Card card,
            BigDecimal amount);

    List<UpcomingPaymentResponse> getUpcomingPayments();

    List<CardStatementBillingResponse> getMyStatements();

    List<CardStatementBillingResponse> getStatementHistory(
            Long cardId);

    NextDueResponse getNextDue(Long cardId);

    String getRecommendation(
            CardStatement statement);
}
