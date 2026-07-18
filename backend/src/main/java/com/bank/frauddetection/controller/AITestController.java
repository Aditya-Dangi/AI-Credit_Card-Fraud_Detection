package com.bank.frauddetection.controller;

import com.bank.frauddetection.ai.dto.AIAnalysisResponse;
import com.bank.frauddetection.ai.service.AIService;
import com.bank.frauddetection.entity.FraudAlert;
import com.bank.frauddetection.entity.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
public class AITestController {

    private final AIService aiService;

    @GetMapping("/api/test-ai")
    public AIAnalysisResponse testAI() {

        Transaction transaction =
                Transaction.builder()
                        .amount(new BigDecimal("75000"))
                        .merchantName("Amazon")
                        .country("USA")
                        .build();

        FraudAlert alert =
                FraudAlert.builder()
                        .fraudReason(
                                "Foreign transaction")
                        .riskScore(90)
                        .build();

        return aiService.analyzeTransaction(
                transaction,
                alert);
    }
}