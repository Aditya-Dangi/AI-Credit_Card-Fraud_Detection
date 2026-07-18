package com.bank.frauddetection.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PaymentRequest {
    private Long cardId;
    private BigDecimal amount;
}
