package com.bank.frauddetection.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class BillingScheduler {

    private final BillingService billingService;

    @Scheduled(cron = "0 5 0 * * *")
    public void generateMonthlyStatements() {
        billingService.generateMonthlyStatements(LocalDate.now());
    }

    @Scheduled(cron = "0 15 0 * * *")
    public void generateDailyReminders() {
        billingService.generateDailyReminders(LocalDate.now());
    }

    @Scheduled(cron = "0 30 0 * * *")
    public void processOverdueStatements() {
        billingService.processOverdueStatements(LocalDate.now());
    }
}
