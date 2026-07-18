package com.bank.frauddetection.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResponse {

    private Long totalUsers;

    private Long totalCards;

    private Long totalTransactions;

    private Long totalFraudAlerts;

    private Long pendingFraudAlerts;

    private Long blockedCards;
}