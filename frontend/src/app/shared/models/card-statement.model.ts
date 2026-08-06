export interface CardStatement {
  id: number;
  cardId: number;
  cardNumber: string;
  statementStartDate: string;
  statementEndDate: string;
  statementDate: string;
  paymentDueDate: string;
  totalSpent: number;
  minimumDue: number;
  outstandingBalance: number;
  interestCharged: number;
  lateFeeCharged: number;
  status: 'UNPAID' | 'PARTIALLY_PAID' | 'PAID' | 'OVERDUE';
  recommendation: string;
  daysRemaining: number;
}

export interface UpcomingPayment {
  cardId: number;
  statementId: number;
  cardNumber: string;
  statementDate: string;
  paymentDueDate: string;
  outstandingBalance: number;
  minimumDue: number;
  recommendation: string;
  daysRemaining: number;
}

export interface NextDue {
  cardId: number;
  statementId?: number;
  statementDate?: string;
  paymentDueDate?: string;
  outstandingBalance: number;
  minimumDue: number;
  recommendedPayment: number;
  recommendation: string;
  daysRemaining?: number;
}
