export interface Dashboard {
  totalCards: number;

  availableCredit?: number;

  currentBalance?: number;

  pendingAlerts?: number;

  monthlySpending?: number[];

  totalUsers?: number;

  totalTransactions?: number;

  totalFraudAlerts?: number;

  pendingFraudAlerts?: number;

  blockedCards?: number;
}
