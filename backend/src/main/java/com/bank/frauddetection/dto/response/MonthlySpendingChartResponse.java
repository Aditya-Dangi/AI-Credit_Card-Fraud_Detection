package com.bank.frauddetection.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySpendingChartResponse {

    private Integer month;
    private String monthName;
    private BigDecimal amount;

}