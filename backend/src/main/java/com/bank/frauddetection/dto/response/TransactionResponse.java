package com.bank.frauddetection.dto.response;

import com.bank.frauddetection.entity.TransactionStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class TransactionResponse {
    private Long id;
    private Long cardId;
    private BigDecimal amount;
    private String merchantName;
    private String country;
    private TransactionStatus status;
    private LocalDateTime transactionTime;
    private String fraudReason;
}
