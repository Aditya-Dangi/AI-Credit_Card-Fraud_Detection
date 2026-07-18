package com.bank.frauddetection.ai.service;

import com.bank.frauddetection.ai.dto.AIAnalysisResponse;
import com.bank.frauddetection.entity.FraudAlert;
import com.bank.frauddetection.entity.Transaction;

public interface AIService {

    AIAnalysisResponse analyzeTransaction(
            Transaction transaction,
            FraudAlert fraudAlert);
}