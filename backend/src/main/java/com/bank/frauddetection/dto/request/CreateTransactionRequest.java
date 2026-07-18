package com.bank.frauddetection.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateTransactionRequest {
    private Long cardId;
    private BigDecimal amount;
    private String merchantName;
    private String country;
}
