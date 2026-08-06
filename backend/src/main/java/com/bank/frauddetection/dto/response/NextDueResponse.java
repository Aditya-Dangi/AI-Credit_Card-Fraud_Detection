package com.bank.frauddetection.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
public class NextDueResponse {
    private Long cardId;
    private Long statementId;
    private LocalDate statementDate;
    private LocalDate paymentDueDate;
    private BigDecimal outstandingBalance;
    private BigDecimal minimumDue;
    private BigDecimal recommendedPayment;
    private String recommendation;
    private Integer daysRemaining;
}
