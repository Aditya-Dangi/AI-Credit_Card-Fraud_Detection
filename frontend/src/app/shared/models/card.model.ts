export interface Card {
  id: number;
  cardNumber: string;
  holderName: string;
  expiryDate: string;
  status: 'ACTIVE' | 'BLOCKED' | 'CLOSED';
  cardType: 'VISA' | 'MASTERCARD' | 'RUPAY';
  creditLimit: number;
  currentBalance: number;
  availableCredit: number;
  billingCycleDay?: number;
  paymentDueDay?: number;
  lastStatementDate?: string | null;
  nextStatementDate?: string | null;
  lastPaymentDate?: string | null;
  nextPaymentDueDate?: string | null;
  currentOutstandingBalance?: number;
  minimumAmountDue?: number;
  interestRate?: number;
  lateFee?: number;
}
