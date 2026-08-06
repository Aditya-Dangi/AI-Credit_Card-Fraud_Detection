package com.bank.frauddetection.dto.response;

import com.bank.frauddetection.entity.CardStatementStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
public class CardStatementBillingResponse {
    private Long id;
    private Long cardId;
    private String cardNumber;
    private LocalDate statementStartDate;
    private LocalDate statementEndDate;
    private LocalDate statementDate;
    private LocalDate paymentDueDate;
    private BigDecimal totalSpent;
    private BigDecimal minimumDue;
    private BigDecimal outstandingBalance;
    private BigDecimal interestCharged;
    private BigDecimal lateFeeCharged;
    private CardStatementStatus status;
    private String recommendation;
    private Integer daysRemaining;
}
