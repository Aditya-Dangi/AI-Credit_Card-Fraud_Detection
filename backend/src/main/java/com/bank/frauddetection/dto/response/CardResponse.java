package com.bank.frauddetection.dto.response;

import com.bank.frauddetection.entity.CardStatus;
import com.bank.frauddetection.entity.CardType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
public class CardResponse {

    private Long id;
    private String cardNumber;
    private String holderName;
    private String expiryDate;
    private CardStatus status;
    private BigDecimal creditLimit;
    private BigDecimal currentBalance;
    private BigDecimal availableCredit;
    private CardType cardType;
    private Integer billingCycleDay;
    private Integer paymentDueDay;
    private LocalDate lastStatementDate;
    private LocalDate nextStatementDate;
    private LocalDate lastPaymentDate;
    private LocalDate nextPaymentDueDate;
    private BigDecimal currentOutstandingBalance;
    private BigDecimal minimumAmountDue;
    private BigDecimal interestRate;
    private BigDecimal lateFee;

}
