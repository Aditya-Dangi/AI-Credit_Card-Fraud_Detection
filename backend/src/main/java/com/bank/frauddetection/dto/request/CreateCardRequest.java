package com.bank.frauddetection.dto.request;

import com.bank.frauddetection.entity.CardType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateCardRequest {
    private BigDecimal creditLimit;
    private CardType cardType;
    private Integer billingCycleDay;
    private Integer paymentDueDay;
    private BigDecimal interestRate;
    private BigDecimal lateFee;
}
