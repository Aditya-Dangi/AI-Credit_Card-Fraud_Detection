package com.bank.frauddetection.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MonthlySpendingResponse {

    private Long cardId;

    private Integer month;

    private Integer year;

    private BigDecimal totalSpent;
}