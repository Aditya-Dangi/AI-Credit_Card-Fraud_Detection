package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.BillingReminderLog;
import com.bank.frauddetection.entity.ReminderType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingReminderLogRepository
        extends JpaRepository<BillingReminderLog, Long> {

    boolean existsByStatementIdAndReminderType(
            Long statementId,
            ReminderType reminderType);
}
