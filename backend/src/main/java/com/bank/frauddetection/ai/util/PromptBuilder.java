package com.bank.frauddetection.ai.util;

import com.bank.frauddetection.entity.FraudAlert;
import com.bank.frauddetection.entity.Transaction;

public class PromptBuilder {
    private PromptBuilder() {
    }
    public static String buildPrompt(
            Transaction transaction,
            FraudAlert alert) {
        return """
                You are a senior banking fraud analyst.                               
                Analyze this transaction.                                
                Transaction Details                              
                Amount: ₹%s
                Merchant: %s
                Country: %s                           
                Rule Engine Result:
                %s        
                Risk Score:
                %d          
                IMPORTANT:         
                Return ONLY valid JSON.    
                Do NOT use markdown.
                Do NOT explain outside JSON.
                Use exactly these values:
                riskLevel:
                LOW
                MEDIUM
                HIGH
                CRITICAL   
                recommendation:
                APPROVE
                REVIEW
                REJECT   
                confidence:
                Integer between 0 and 100.
                Format:          
                {
                  "riskLevel":"",
                  "confidence":0,
                  "recommendation":"",
                  "explanation":""
                }
                """
                .formatted(
                        transaction.getAmount(),
                        transaction.getMerchantName(),
                        transaction.getCountry(),
                        alert.getFraudReason(),
                        alert.getRiskScore()
                );
    }
}