package com.bank.frauddetection.repository.projection;

import java.math.BigDecimal;

public interface MonthlySpendingProjection {
    Integer getMonth();
    BigDecimal getAmount();

}