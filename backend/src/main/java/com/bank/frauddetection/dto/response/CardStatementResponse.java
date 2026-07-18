package com.bank.frauddetection.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class CardStatementResponse {

    private Long cardId;

    private BigDecimal creditLimit;

    private BigDecimal currentBalance;

    private BigDecimal availableCredit;

    private List<TransactionResponse> transactions;
}