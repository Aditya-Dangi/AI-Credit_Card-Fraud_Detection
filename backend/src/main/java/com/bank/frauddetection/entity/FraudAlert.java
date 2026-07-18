package com.bank.frauddetection.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_alerts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long cardId;
    private Long transactionId;
    private String fraudReason;
    private Integer riskScore;
    private String reviewStatus;
    private LocalDateTime createdAt;
    private String aiRiskLevel;
    @Column(length = 5000)
    private String aiExplanation;
    @Column(length = 1000)
    private String aiRecommendation;
    private Integer aiConfidence;
    private String aiModel;
}