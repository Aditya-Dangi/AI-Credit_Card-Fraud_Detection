package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.Transaction;
import com.bank.frauddetection.entity.TransactionStatus;
import com.bank.frauddetection.repository.projection.MonthlySpendingProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCardId(Long cardId);

    List<Transaction> findByCardUserId(Long userId);

    long countByCardIdAndTransactionTimeAfter(
            Long cardId,
            LocalDateTime time);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findByTransactionTimeBetween(
            LocalDateTime start,
            LocalDateTime end);

    @Query("""
        SELECT COALESCE(SUM(t.amount),0)
        FROM Transaction t
        WHERE t.card.id = :cardId
        AND t.transactionTime BETWEEN :start AND :end
        AND t.status = 'SUCCESS'
    """)
    BigDecimal getSuccessfulSpendingBetween(
            Long cardId,
            LocalDateTime start,
            LocalDateTime end);

    @Query("""
        SELECT COALESCE(SUM(t.amount),0)
        FROM Transaction t
        WHERE t.card.id = :cardId
        AND YEAR(t.transactionTime) = :year
        AND MONTH(t.transactionTime) = :month
        AND t.status = 'SUCCESS'
    """)
    BigDecimal getMonthlySpending(
            Long cardId,
            Integer year,
            Integer month);

    @Query("""
        SELECT
        MONTH(t.transactionTime) as month,
        COALESCE(SUM(t.amount),0) as amount
        FROM Transaction t
        WHERE t.card.id = :cardId
        AND YEAR(t.transactionTime) = :year
        AND t.status='SUCCESS'
        GROUP BY MONTH(t.transactionTime)
        ORDER BY MONTH(t.transactionTime)
    """)
    List<MonthlySpendingProjection> getYearlySpending(
            Long cardId,
            Integer year);
}
