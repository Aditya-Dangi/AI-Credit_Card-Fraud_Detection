package com.bank.frauddetection.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class PaymentResponse {
    private Long id;
    private Long cardId;
    private BigDecimal amount;
    private LocalDateTime paymentTime;
    private BigDecimal remainingBalance;
    private BigDecimal availableCredit;
    private String cardNumber;
    private Long statementId;
    private BigDecimal minimumDue;
    private BigDecimal outstandingBalance;
    private LocalDate nextPaymentDueDate;
    private String recommendation;
}
