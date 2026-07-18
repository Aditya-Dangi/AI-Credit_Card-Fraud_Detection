package com.bank.frauddetection.ai.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIAnalysisResponse {
    private String riskLevel;
    private Integer confidence;
    private String recommendation;
    private String explanation;
}