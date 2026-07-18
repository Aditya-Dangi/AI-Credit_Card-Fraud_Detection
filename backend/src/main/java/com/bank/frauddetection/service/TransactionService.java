package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.request.CreateTransactionRequest;
import com.bank.frauddetection.dto.response.CardStatementResponse;
import com.bank.frauddetection.dto.response.MonthlySpendingChartResponse;
import com.bank.frauddetection.dto.response.MonthlySpendingResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.entity.TransactionStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionService {
    TransactionResponse createTransaction(CreateTransactionRequest request);

    List<TransactionResponse> getAllTransactions();

    List<TransactionResponse> getMyTransactions();

    List<TransactionResponse> getTransactionsByCard(Long cardId);

    List<TransactionResponse> getTransactionsByStatus(TransactionStatus status);

    List<TransactionResponse> getTransactionsBetweenDates(
            LocalDateTime start,
            LocalDateTime end);

    MonthlySpendingResponse getMonthlySpending(
            Long cardId,
            Integer year,
            Integer month);

    CardStatementResponse getCardStatement(Long cardId);

    List<MonthlySpendingChartResponse>
    getYearlySpending(
            Long cardId,
            Integer year);
}
