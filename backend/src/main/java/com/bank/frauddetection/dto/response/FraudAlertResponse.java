package com.bank.frauddetection.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlertResponse {
    private Long id;
    private Long userId;
    private Long cardId;
    private Long transactionId;
    private String fraudReason;
    private Integer riskScore;
    private String reviewStatus;
    private LocalDateTime createdAt;

    private String aiRiskLevel;
    private String aiExplanation;
    private String aiRecommendation;
    private Integer aiConfidence;
    private String aiModel;
}