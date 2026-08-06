package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.CardStatement;
import com.bank.frauddetection.entity.CardStatementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CardStatementRepository
        extends JpaRepository<CardStatement, Long> {

    boolean existsByCardIdAndStatementDate(
            Long cardId,
            LocalDate statementDate);

    List<CardStatement> findByCardUserIdOrderByStatementDateDesc(
            Long userId);

    List<CardStatement> findByCardIdOrderByStatementDateDesc(
            Long cardId);

    Optional<CardStatement>
    findFirstByCardIdAndStatusInOrderByStatementDateDesc(
            Long cardId,
            Collection<CardStatementStatus> statuses);

    List<CardStatement> findByStatusInAndPaymentDueDate(
            Collection<CardStatementStatus> statuses,
            LocalDate paymentDueDate);

    List<CardStatement> findByStatusInAndPaymentDueDateBefore(
            Collection<CardStatementStatus> statuses,
            LocalDate paymentDueDate);
}
