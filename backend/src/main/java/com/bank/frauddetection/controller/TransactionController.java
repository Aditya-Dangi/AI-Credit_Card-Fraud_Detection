package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.CreateTransactionRequest;
import com.bank.frauddetection.dto.response.CardStatementResponse;
import com.bank.frauddetection.dto.response.MonthlySpendingChartResponse;
import com.bank.frauddetection.dto.response.MonthlySpendingResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.entity.Transaction;
import com.bank.frauddetection.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.bank.frauddetection.entity.TransactionStatus;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public TransactionResponse createTransaction(
            @RequestBody CreateTransactionRequest request
            ){
        return transactionService.createTransaction(request);
    }

    @GetMapping
    public List<TransactionResponse> getAllTransaction(){
        return transactionService.getAllTransactions();
    }

    @GetMapping("/my-transactions")
    public List<TransactionResponse>
    getMyTransactions() {
        return transactionService.getMyTransactions();
    }

    @GetMapping("/card/{cardId}")
    public List<TransactionResponse>
    getByCard(
            @PathVariable Long cardId) {

        return transactionService
                .getTransactionsByCard(cardId);
    }

    @GetMapping("/status/{status}")
    public List<TransactionResponse>
    getByStatus(
            @PathVariable
            TransactionStatus status) {

        return transactionService
                .getTransactionsByStatus(status);
    }

    @GetMapping("/date-range")
    public List<TransactionResponse>
    getByDateRange(

            @RequestParam
            LocalDateTime start,

            @RequestParam
            LocalDateTime end) {

        return transactionService
                .getTransactionsBetweenDates(
                        start,
                        end);
    }

    @GetMapping("/card/{cardId}/monthly-spending")
    public MonthlySpendingResponse
    getMonthlySpending(

            @PathVariable Long cardId,

            @RequestParam Integer year,

            @RequestParam Integer month) {

        return transactionService
                .getMonthlySpending(
                        cardId,
                        year,
                        month);
    }

    @GetMapping("/card/{cardId}/statement")
    public CardStatementResponse
    getStatement(
            @PathVariable Long cardId) {

        return transactionService
                .getCardStatement(cardId);
    }

    @GetMapping("/card/{cardId}/yearly-spending")
    public List<MonthlySpendingChartResponse>
    getYearlySpending(

            @PathVariable Long cardId,

            @RequestParam Integer year) {

        return transactionService.getYearlySpending(
                cardId,
                year);

    }
}
