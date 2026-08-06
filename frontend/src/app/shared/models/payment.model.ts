export interface Payment {
  id: number;
  cardId: number;
  amount: number;
  paymentTime: string;
  remainingBalance: number;
  availableCredit: number;
  statementId?: number;
  minimumDue?: number;
  outstandingBalance?: number;
  nextPaymentDueDate?: string;
  recommendation?: string;
}
